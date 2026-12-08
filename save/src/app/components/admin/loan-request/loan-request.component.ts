import { Component } from '@angular/core';
import { NgForm } from '@angular/forms';
import { Title } from '@angular/platform-browser';
import { catchError, forkJoin, map, Observable, of } from 'rxjs';
import { DATATABLE_FR } from 'src/app/core/config/datatable-fr';
import { LoanRequestStatus } from 'src/app/core/enum/LoanRequestStatus';
import { ProcessStatus } from 'src/app/core/enum/ProcessStatus';
import { CustomerLoanRequestCount } from 'src/app/core/models/CustomerLoanRequestCount';
import { LoanRequest } from 'src/app/core/models/LoanRequest';
import { LoanRequestProcess } from 'src/app/core/models/LoanRequestProcess';
import { LoanRequestStatistics } from 'src/app/core/models/LoanRequestStatistics';
import { LoanRequestYearCount } from 'src/app/core/models/LoanRequestYearCount';
import { AuthService } from 'src/app/services/authentication/auth.service';
import { LoanRequestService } from 'src/app/services/loan-request/loan-request.service';
import { SettingService } from 'src/app/services/setting/setting.service';

declare var $: any;

@Component({
  selector: 'app-loan-request',
  templateUrl: './loan-request.component.html',
  styleUrls: ['./loan-request.component.css']
})
export class LoanRequestComponent {
      loanRequests: LoanRequest[] = [];
      loanRequestsStat: LoanRequest[] = [];
      customersCount: CustomerLoanRequestCount[] = [];
      loanRequestYearCounts: LoanRequestYearCount[] = [];

      selectedLoanRequest: LoanRequest | null = null;

      totalLoanPayment = 0;

      error: string = '';
      errorMessage = '';

      publicId: any;

      userName!: string;
      numCard!: string;

      loanStatus = Object.values(LoanRequestStatus);
      loanRequestStatus = LoanRequestStatus;

      processStatus = Object.values(ProcessStatus);
      procStatus = ProcessStatus;

      requestStatus: LoanRequestStatus | null = null;

      totalLoanRequest = 0;
      year = 0;

      statistics?: LoanRequestStatistics;

      dataTable: any;

      currentCustomerId!: number;
      currentCustomerLastName!: string;
      currentCustomerFirstName!: string;

      loanRequestProcess: LoanRequestProcess = {

        status: null,

        startDate:  null,

        endDate: null,

        monthlyPayment: null,

        adminComment: null,

        interestRate: null

      }

      statusInfo = true;

      setting$ = this.settingService.setting$;
      isAdmin$ = this.authService.isAdmin$;
      isSupAdmin$ = this.authService.isSupAdmin$

      constructor(
        private titleService: Title,
        private loanRequestService: LoanRequestService,
        private settingService: SettingService,
        private authService: AuthService
      ) {
        this.settingService.setting$.subscribe(setting => {
          if (setting?.nameApp) {
            this.titleService.setTitle(`Demandes | ${setting.nameApp}`);
          }
        });
      }

      ngOnInit(): void {
        this.fetchLoanRequests();
        this.getAllLoanRequests();
        this.loadStatistics();
        this.loadLoanRequestCountByYear();
        this.initLoanRequestForm();
      }

      private initLoanRequestForm(){

        this.loanRequestProcess = {
          status: null,
          startDate:  null,
          endDate: null,
          monthlyPayment: null,
          adminComment: null,
          interestRate: null
        }
      }

      getAllLoanRequests(){
        this.loanRequestService.getAll()
          .subscribe({
            next: (data) => {
              this.totalLoanRequest = data.length;
            },
            error: (error) => {
              console.error('Erreur lors du chargement des demandes', error);
            }
        });
      }

      openDeleteModal(loanRequest: LoanRequest){
        this.selectedLoanRequest = loanRequest;
        this.showModal('deleteModal');

      }

      openStatusModal(loanRequest: LoanRequest){
        this.initLoanRequestForm();
        this.requestStatus = null;
        this.selectedLoanRequest = loanRequest;
        this.publicId = loanRequest.publicId;
        this.showModal('statusModal');

      }

      openDetailModal(loanRequest: LoanRequest){
        this.selectedLoanRequest = loanRequest;
        this.loanRequestService.processLoanRequestStatus(
          this.loanRequestStatus.EN_ETUDE,
          loanRequest.publicId!).subscribe({
            next: () => {
              // Mise à jour du tableau principal
              this.fetchLoanRequests();

              // Rchargement les cartes
              this.loadLoanRequests();
              this.showModal('detailModal');
            },
            error: err => this.error = err.message
          })

      }

      openStatPayment(){
        this.showModal('statModal');
      }

      onLoanRequestStatusChange(event: Event): void {

        this.year = 0;

        const value = (event.target as HTMLSelectElement).value;

        if (!value) {

          this.requestStatus = null;
          this.loanRequestsStat = [];

          return;
        }

        this.requestStatus = value as LoanRequestStatus;

        this.loadLoanRequestByStatus(this.requestStatus);
      }

      loadLoanRequestByStatus(status: LoanRequestStatus): void {

        this.loanRequestService.getByStatus(status)
          .subscribe({
            next: (data) => {
              this.loanRequestsStat = data;
            },
            error: (error) => {
              console.error('Erreur lors du chargement des demandes', error);
            }
          });
      }

      onYearChange(event: globalThis.Event) {

          const value = (event.target as HTMLSelectElement).value;

          if (value !== null) {

            this.year = Number(value);

            this.loadLoanRequestByStatusAndYear(this.requestStatus!, this.year);

          } else {
            this.year = 0;
          }
      }


      loadLoanRequestsByStatusAndYear(status: LoanRequestStatus, year: number): void {

        this.loanRequestService.getByStatusAndYear(status, year)
          .subscribe({
            next: (data) => {
              this.loanRequestsStat = data;
            },
            error: (error) => {
              console.error('Erreur lors du chargement des commandes', error);
            }
          });
      }

      deleteLoanRequest(publicId: string){

        if (!this.authService.isSupAdmin()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        this.loanRequestService.deleteLoanRequest(publicId).subscribe({
          next: ()=>{
              this.hideModal('deleteModal')

              // Mise à jour du tableau principal
              this.fetchLoanRequests();

              // Rchargement les cartes
              this.loadLoanRequests();
          },
          error: err => this.error = err.message
        });
      }

      fetchLoanRequests(): void {

        this.loanRequestService.getCountLoanRequestByUser().subscribe({
          next: (data) => {
            this.customersCount = data;

            // Récupérer le nombre de demande EN ATTENTE ou EN ETUDE pour chaque client
            const requests = this.customersCount.map(customer =>
              this.getLoanRequestAndStatusCount(customer.customerId).pipe(
                catchError(() => of(0)),
                map(count => ({
                  customer,
                  statusCount: count
                }))
              )
            );

            forkJoin(requests).subscribe({
              next: (results) => {
                // Détruire l'ancienne instance
                if ($.fn.DataTable.isDataTable('#datatablesSimple')) {
                  $('#datatablesSimple').DataTable().destroy();
                }

                const rows = results.map(({ customer, statusCount }) => {

                  let actionStatus = `
                    <span>
                      0
                    </span>
                  `;

                  if(statusCount > 0 ){
                    actionStatus = `
                    <b class="text-warning">
                      ${ statusCount }
                    </b>`;
                  }

                  const actionHtml = `
                    <div class="d-flex justify-content-center gap-1">

                      <button
                        type="button"
                        class="btn btn-sm btn-outline-info detail-btn"
                        data-id="${customer.customerPublicId}"
                        title="Voir les détails">
                        <i class="fa fa-eye"></i>
                      </button>
                    </div>
                  `;

                  return [
                    `${customer.customerLastName ?? ''} ${customer.customerFirstName ?? ''}`.trim(),
                    customer.loanRequestCount ?? '',
                    actionStatus,
                    actionHtml
                  ]});

                  this.dataTable = $('#datatablesSimple').DataTable({
                          data: rows,
                          language: DATATABLE_FR,
                          pageLength: 10,
                          lengthMenu: [5, 10, 25, 50],
                          searching: true,
                          ordering: true,
                          destroy: true,
                          columnDefs: [
                              {
                                  targets: 0,
                                  className: 'text-start'
                              },
                              {
                                  targets: 1,
                                  className: 'text-start'
                              },
                              {
                                  targets: 2,
                                  className: 'text-center'
                              }
                          ]
                  });

                  console.log(
                    'DataTable actualisé avec',
                    this.customersCount.length,
                    'Clients'
                  );

                  // Brancher les événements sur les boutons
                  this.initDataTableEvents();
              },
              error: (err) => {
                this.error = err.message;
              }
            });


          },
          error: err => this.error = err.message
        });

      }

      private initDataTableEvents(): void {

        // Supprimer les anciennes cartes
        $('#datatablesSimple tbody').off('click', '.detail-btn');

        // DETAIL
        $('#datatablesSimple tbody').on(
          'click',
          '.detail-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const customerCount = this.customersCount.find(
              c => c.customerPublicId === publicId
            );

            if (customerCount) {
              this.openLoansModal(customerCount?.customerId, customerCount?.customerLastName, customerCount?.customerFirstName);
            }
          }
        );
      }

      openLoansModal(customerId: number, customerLastName: string, customerFirstName: string){

        this.currentCustomerId = customerId;
        this.currentCustomerLastName = customerLastName;
        this.currentCustomerFirstName = customerFirstName;

        this.loadLoanRequests();

      }

      loadLoanRequests() {

        this.userName = `${this.currentCustomerLastName ?? ''} ${this.currentCustomerFirstName ?? ''}`.trim();

        this.loanRequestService.getByCustomer(this.currentCustomerId).subscribe({

          next: (data) => {

            this.loanRequests = data;

            // Détruire l'ancienne instance DataTable
            if ($.fn.DataTable.isDataTable('#loanRequestsTable')) {
              $('#loanRequestsTable').DataTable().clear().destroy();
            }

            const rows = this.loanRequests.map(loanRequest => {

               // --------------------------------------------------
              // Statut de fin
              // --------------------------------------------------
              let finsihedHtml = ``;

              if (loanRequest.status == LoanRequestStatus.ACCEPTEE){

                finsihedHtml =  `
                  <span class="card-status status-active">
                    <i class="fa fa-hourglass-half"></i>
                    En cours
                  </span> `;

                if (loanRequest.finished){
                  finsihedHtml =  `
                    <span class="card-status status-closed">
                      <i class="fa fa-lock"></i>
                      Terminée
                    </span> `;
                }
              }

              // --------------------------------------------------
              // Statut du paiement
              // --------------------------------------------------
              let statutHtml =  ``;

              if (loanRequest.status == LoanRequestStatus.EN_ATTENTE){
                statutHtml =  `
                  <span class="card-status status-active">
                    <i class="fa fa-hourglass-half"></i>
                    En attente
                  </span> `;
              }
              if( loanRequest.status == LoanRequestStatus.ANNULEE){
                statutHtml =  `
                  <span class="card-status status-closed">
                    <i class="fa fa-lock"></i>
                    Annulée
                  </span> `;
               }
               if( loanRequest.status == LoanRequestStatus.REFUSEE){
                statutHtml =  `
                  <span class="card-status card-abandoned">
                    <i class="fa fa-minus-circle"></i>
                    Refusée
                  </span> `;
              }

              if (loanRequest.status == LoanRequestStatus.ACCEPTEE){
                statutHtml =  `
                  <span class="card-status card-activate">
                    <i class="fa fa-check-circle"></i>
                    Acceptée
                  </span> `;
              }

              if( loanRequest.status == LoanRequestStatus.EN_ETUDE){
                statutHtml = `
                    <button
                      type="button"
                      class="btn btn-sm btn-outline-warning status-btn"
                      data-id="${loanRequest.publicId}">
                        <i class="fa fa-refresh"></i>
                       En cours
                    </button>
                  `;
              }

              // --------------------------------------------------
              // Actions
              // --------------------------------------------------
              const actionsHtml = `
                <div class="d-flex justify-content-center gap-1">

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-info detail-btn"
                    data-id="${loanRequest.publicId}"
                    title="Détail">
                    <i class="fa fa-eye"></i>
                  </button>

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-danger delete-btn"
                    data-id="${loanRequest.publicId}"
                    title="Supprimer">
                    <i class="fa fa-trash"></i>
                  </button>

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-dark pdf-btn"
                    data-id="${loanRequest.publicId}"
                    title="Télécharger">
                    <i class="fa fa-download"></i>
                  </button>

                </div>
              `;

              // --------------------------------------------------
              // Ligne DataTable
              // --------------------------------------------------
              return [
                loanRequest.amount ?? '',
                loanRequest.durationMonths ?? '',
                loanRequest.createdAt
                  ? new Date(loanRequest.createdAt).toLocaleDateString('fr-FR', {
                    day: '2-digit',
                    month: '2-digit',
                    year: 'numeric',
                    hour: '2-digit',
                    minute: '2-digit'
                  })
                : '',
                finsihedHtml,
                statutHtml,
                actionsHtml
              ];
            });

            // --------------------------------------------------
            // Initialisation DataTable
            // --------------------------------------------------
            this.dataTable = $('#loanRequestsTable').DataTable({

              data: rows,

              language: DATATABLE_FR,

              pageLength: 10,

              lengthMenu: [5, 10, 25, 50],

              searching: true,

              ordering: true,

              destroy: true,

              columnDefs: [
                {
                  targets: '_all',
                  className: 'text-center'
                }
              ]
            });

            console.log(
              'DataTable actualisée avec',
              this.loanRequests.length,
              'paiements'
            );

            // Brancher les événements sur les boutons
            this.initDataTableEventPayments();

            this.showModal('loanRequestsModal');
          },

          error: (err) => {
            console.error('Erreur lors du chargement des demandes :', err);
          }
        });
      }



      private initDataTableEventPayments(): void {

        // Supprimer les anciennes payments
        $('#loanRequestsTable tbody').off('click', '.status-btn');
        $('#loanRequestsTable tbody').off('click', '.detail-btn');
        $('#loanRequestsTable tbody').off('click', '.delete-btn');
        $('#loanRequestsTable tbody').off('click', '.pdf-btn');

        // STATUS
        $('#loanRequestsTable tbody').on(
          'click',
          '.status-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const loanRequest = this.loanRequests.find(
              c => c.publicId === publicId
            );

            if (loanRequest) {
              this.openStatusModal(loanRequest);
            }
          }
        );

        // DETAIL
        $('#loanRequestsTable tbody').on(
          'click',
          '.detail-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const loanRequest = this.loanRequests.find(
              c => c.publicId === publicId
            );

            if (loanRequest) {
              this.openDetailModal(loanRequest);
            }
          }
        );

        // PDF
        $('#loanRequestsTable tbody').on(
          'click',
          '.pdf-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const loanRequest = this.loanRequests.find(
              c => c.publicId === publicId
            );

            if (loanRequest) {
              this.downloadPdf(loanRequest.publicId!);
            }
          }
        );

        // DELETE
        $('#loanRequestsTable tbody').on(
          'click',
          '.delete-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const loanRequest = this.loanRequests.find(
              c => c.publicId === publicId
            );

            if (loanRequest) {
              this.openDeleteModal(loanRequest);
            }
          }
        );

      }

      /**
       * Ouvrir la modale d'ajout
       */
      openStatModal(): void {

        this.showModal('statModal');
      }



      loadLoanRequestByStatusAndYear(status: LoanRequestStatus, year: number): void {

        this.loanRequestService.getByStatusAndYear(
            status,
            year
          )
          .subscribe({
            next: (request) => {
              this.loanRequestsStat = request;
            },
            error: (error) => {
              console.error(
                'Erreur de chargement de données:',
                error
              );
            }
          });

      }

      processLoanRequest(form: NgForm) {

        if (!this.authService.isAdmin()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        if (form.invalid) {
          return;
        }

        this.loanRequestService.process(this.publicId, this.loanRequestProcess).subscribe({
          next: () => {
            this.statusInfo = false;

            this.requestStatus = null;

            this.fetchLoanRequests();

            this.loadLoanRequests();

            this.hideModal('statusModal');

            this.showModal('infoModal');
          },
          error: (err) => {
            console.log(err);

            this.errorMessage = err.error;

          }
        });
      }

      loadStatistics(): void {
        this.loanRequestService.getStatistics().subscribe({
          next: (data) => {
            this.statistics = data;
          },
          error: (error) => {
            console.error(
              'Erreur lors du chargement des statistiques',
              error
            );
          }
        });
      }

      loadLoanRequestCountByYear(): void {

        this.loanRequestService
          .countLoanRequestByYear()
          .subscribe({
            next: (data) => {
              this.loanRequestYearCounts = data;
            },
            error: (error) => {
              console.error(
                'Erreur lors du chargement du nombre de demandes par année',
                error
              );
            }
          });
      }

      getLoanRequestAndStatusCount(userId: number): Observable<number> {
        return this.loanRequestService.countByCustomerAndStatus(userId);
      }


      calculateMonthlyPayment(): void {
        const amount = Number(this.selectedLoanRequest?.amount);
        const durationMonths = Number(this.selectedLoanRequest?.durationMonths);
        const interestRate = this.loanRequestProcess.interestRate;

        // Vérifier les données nécessaires
        if (
          this.selectedLoanRequest?.amount == null ||
          this.selectedLoanRequest?.durationMonths == null ||
          interestRate == null ||
          !Number.isFinite(amount) ||
          !Number.isFinite(durationMonths) ||
          !Number.isFinite(interestRate) ||
          amount < 0 ||
          durationMonths <= 0 ||
          interestRate < 0
        ) {
          this.totalLoanPayment = 0;
          this.loanRequestProcess.monthlyPayment = null;
          return;
        }

        // Calculer les intérêts
        const interestAmount = (amount * interestRate) / 100;

        // Calculer le montant total à rembourser
        const totalPayment = amount + interestAmount;

        // Calculer la mensualité
        const monthlyPayment = totalPayment / durationMonths;

        // Enregistrer les résultats avec deux décimales
        this.totalLoanPayment = Math.round(totalPayment * 100) / 100;

        this.loanRequestProcess.monthlyPayment =
          Math.round(monthlyPayment * 100) / 100;
      }


      downloadPdf(loanRequestPublicId: string) {

        this.loanRequestService.downloadPdfLoanRequest(loanRequestPublicId).subscribe(blob => {

          const url = window.URL.createObjectURL(blob);

          const a = document.createElement('a');

          a.href = url;

          a.download = 'loan_contract.pdf';

          a.click();

          window.URL.revokeObjectURL(url);

        });

      }

      private showModal(id: string) {
        $('#' + id).modal('show');
      }

      private hideModal(id: string) {
        $('#' + id).modal('hide');
      }
}
