import { Component } from '@angular/core';
import { NgForm } from '@angular/forms';
import { Title } from '@angular/platform-browser';
import { DATATABLE_FR } from 'src/app/core/config/datatable-fr';
import { Customer } from 'src/app/core/models/Customer';
import { LoanPayment } from 'src/app/core/models/LoanPayment';
import { LoanPaymentCount } from 'src/app/core/models/LoanPaymentCount';
import { LoanPaymentHistory } from 'src/app/core/models/LoanPaymentHistory';
import { LoanRequest } from 'src/app/core/models/LoanRequest';
import { AuthService } from 'src/app/services/authentication/auth.service';
import { LoanPaymentService } from 'src/app/services/loan-payment/loan-payment.service';
import { LoanRequestService } from 'src/app/services/loan-request/loan-request.service';
import { SettingService } from 'src/app/services/setting/setting.service';


declare var $: any;

@Component({
  selector: 'app-loan-payment',
  templateUrl: './loan-payment.component.html',
  styleUrls: ['./loan-payment.component.css']
})
export class LoanPaymentComponent {
      loanPayments: LoanPayment[] = [];
      customersCount:LoanPaymentCount[] = [];
      loanRequests: LoanRequest[] = [];
      customers: Customer[] = [];

      yearMonths: string[] = [];

      loanPaymentHistory: LoanPaymentHistory[] = [];

      selectedLoanPayment: LoanPayment | null = null;

      historyLoading = false;
      historyError = '';

      error: string = '';
      errorMessage = '';
      info = '';

      publicId: any;
      submitted = false;

      userName!: string;

      month: string | null = null;
      userId: number | null = null;


      dataTable: any;

      currentLoanRequestId!: number;
      currentCustomerLastName!: string;
      currentCustomerFirstName!: string;
      finished!: boolean;

      loanPayment: LoanPayment = {
        loanRequestId: 0,
        month: null,
        amount: null,
        comment: ''
      };

      setting$ = this.settingService.setting$;
      isAdmin$ = this.authService.isAdmin$;
      isSupAdmin$ = this.authService.isSupAdmin$

      constructor(
        private titleService: Title,
        private loanPaymentService: LoanPaymentService,
        private loanRequestService: LoanRequestService,
        private settingService: SettingService,
        private authService: AuthService
      ) {
        this.settingService.setting$.subscribe(setting => {
          if (setting?.nameApp) {
            this.titleService.setTitle(`Paiement de prêts | ${setting.nameApp}`);
          }
        });
      }

      ngOnInit(): void {
        this.fetchLoanPayments();
        this.getLoanRequestsAccepted();
        this.resetLoanPaymentForm();
      }

      private resetLoanPaymentForm() {
        this.loanPayment = {
          loanRequestId: 0,
          month: null,
          amount: null,
          comment: ''
        };
      }

      openDeleteModal(loanPayment: LoanPayment){
        this.selectedLoanPayment = loanPayment;
        this.showModal('deleteModal');

      }

      openDetailModal(loanPayment: LoanPayment){
        this.selectedLoanPayment = loanPayment;
        this.showModal('detailModal');
      }

      onLoanRequestChange(event: Event): void {

        const value = (event.target as HTMLSelectElement).value;

        if (!value) {
          this.loanPayment.loanRequestId = 0;
          this.submitted = false;
          return;
        }

        this.loanPayment.loanRequestId = Number(value);

        this.loadLoanRequestMonths(this.loanPayment.loanRequestId!);

      }

      loadLoanRequestMonths(loanRequestId: number){
        this.loanRequestService.getLoanRequestMonths(loanRequestId).subscribe({
          next: (months) => {
            this.yearMonths = months;
          },

          error: (err) => {
            console.error('Erreur lors du chargement de l’utilisateur :', err);
            this.loanPayment.loanRequestId = 0;
            this.yearMonths = [];
          }
        });
      }

      deleteLoanPayment(loanPayment:  LoanPayment){

        if (!this.authService.isSupAdmin()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        this.loanPaymentService.deleteLoanPayment(loanPayment.publicId!).subscribe({
          next: ()=>{

            const loanRequestId = loanPayment.loanRequestId!;

              this.hideModal('deleteModal')

              // Mise à jour du tableau principal
              this.fetchLoanPayments();

              // Rchargement les cartes
              this.loadLoanPayments();

              // Afficher le statut mis à jour
              this.getLoanRequestById(loanRequestId)

          },
          error: err => this.error = err.message
        });
      }

      fetchLoanPayments(): void {

        this.loanPaymentService.countByLoanRequest().subscribe({
          next: (data) => {
            this.customersCount = data;

            // Détruire l'ancienne instance
            if ($.fn.DataTable.isDataTable('#datatablesSimple')) {
              $('#datatablesSimple').DataTable().destroy();
            }

            const rows = this.customersCount.map(customer => {

              const actionHtml = `
                <div class="d-flex justify-content-center gap-1">

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-info detail-btn"
                    data-id="${customer.loanRequestPublicId}"
                    title="Voir les détails">
                    <i class="fa fa-eye"></i>
                  </button>
                </div>
              `;

              let finishedAction = ``;

              if(customer.finished){
                finishedAction = `
                <span class="card-status status-closed">
                    <i class="fa fa-lock"></i>
                    Terminé
                </span>
              `;
              }else{
                finishedAction = `
                <span class="card-status card-abandoned">
                    <i class="fa fa-hourglass-half"></i>
                    En cours
                </span>
              `;
              }

              return [
                `${customer.customerLastName ?? ''} ${customer.customerFirstName ?? ''}`.trim(),
                customer.startDate
                ? new Date(customer.startDate).toLocaleDateString('fr-FR', {
                      day: '2-digit',
                      month: '2-digit',
                      year: 'numeric'
                    })
                  : '',
                customer.endDate
                ? new Date(customer.endDate).toLocaleDateString('fr-FR', {
                      day: '2-digit',
                      month: '2-digit',
                      year: 'numeric'
                    })
                  : '',
                finishedAction,
                customer.paymentCount ?? '',
                actionHtml
              ]
            });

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
                              targets: [1,2,3, 4],
                              className: 'text-center'
                          }
                      ]
            });

            console.log(
              'DataTable actualisé avec',
              this.customersCount.length,
              'payments de prêts'
            );

            // Brancher les événements sur les boutons
            this.initDataTableEvents();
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
              c => c.loanRequestPublicId === publicId
            );

            if (customerCount) {
              this.openUnpaidMonthsModal(
                customerCount?.loanRequestId,
                customerCount?.customerLastName,
                customerCount?.customerFirstName,
                customerCount?.finished
              );
            }
          }
        );
      }

      openUnpaidMonthsModal(
        loanRequestId: number,
        customerLastName: string,
        customerFirstName: string,
        finished: boolean
      ){

        this.currentLoanRequestId = loanRequestId;
        this.currentCustomerLastName = customerLastName;
        this.currentCustomerFirstName = customerFirstName;
        this.finished = finished;
        this.loadLoanPayments();

      }

      loadLoanPayments() {

        this.userName = `${this.currentCustomerLastName ?? ''} ${this.currentCustomerFirstName ?? ''}`.trim();

        this.loanPaymentService.findByLoanRequest(this.currentLoanRequestId).subscribe({

          next: (data) => {

            this.loanPayments = data;

            // Détruire l'ancienne instance DataTable
            if ($.fn.DataTable.isDataTable('#loanPaymentsTable')) {
              $('#loanPaymentsTable').DataTable().clear().destroy();
            }

            const rows = this.loanPayments.map(loanPayment => {

              // --------------------------------------------------
              // Actions
              // --------------------------------------------------
              let actionsHtml = ``;
              if (this.authService.isSupAdmin()){
                actionsHtml = `
                <div class="d-flex justify-content-center gap-1">
                  <button
                    type="button"
                    class="btn btn-sm btn-outline-primary history-btn"
                    data-id="${loanPayment.publicId}"
                    title="Historiquer">
                    <i class="fa fa-history"></i>
                  </button>

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-warning update-btn"
                    data-id="${loanPayment.publicId}"
                    title="Modifier">
                    <i class="fa fa-pencil"></i>
                  </button>

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-danger delete-btn"
                    data-id="${loanPayment.publicId}"
                    title="Supprimer">
                    <i class="fa fa-trash"></i>
                  </button>

                </div>
              `;
              }else{
                actionsHtml = `
                <div class="d-flex justify-content-center gap-1">

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-warning update-btn"
                    data-id="${loanPayment.publicId}"
                    title="Modifier">
                    <i class="fa fa-pencil"></i>
                  </button>

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-danger delete-btn"
                    data-id="${loanPayment.publicId}"
                    title="Supprimer">
                    <i class="fa fa-trash"></i>
                  </button>

                </div>
              `;
              }
              // --------------------------------------------------
              // Ligne DataTable
              // --------------------------------------------------
              return [
                loanPayment.amount,
                loanPayment.month
                  ? new Date(loanPayment.month).toLocaleDateString('fr-FR', {
                    day: '2-digit',
                    month: '2-digit',
                    year: 'numeric'
                  })
                : '',
                loanPayment.paymentDate
                  ? new Date(loanPayment.paymentDate).toLocaleDateString('fr-FR', {
                    day: '2-digit',
                    month: '2-digit',
                    year: 'numeric'
                  })
                : '',
                `${loanPayment.adminLastName ?? ''} ${loanPayment.adminFirstName ?? ''}`.trim(),
                loanPayment.createdAt
                  ? new Date(loanPayment.createdAt).toLocaleDateString('fr-FR', {
                    day: '2-digit',
                    month: '2-digit',
                    year: 'numeric',
                    hour:  '2-digit',
                    minute:  '2-digit'
                  })
                : '',
                actionsHtml
              ];
            });

            const showActions = this.authService.isSupAdmin() === true || this.authService.isAdmin();

            // --------------------------------------------------
            // Initialisation DataTable
            // --------------------------------------------------
            this.dataTable = $('#loanPaymentsTable').DataTable({

              data: rows,

              language: DATATABLE_FR,

              pageLength: 10,

              lengthMenu: [5, 10, 25, 50],

              searching: true,

              ordering: true,

              destroy: true,

              columnDefs: [
                {
                  targets: [0,1,2,4,5],
                  className: 'text-center'
                },
                {
                  targets: 3,
                  className: 'text-start'
                },
                {
                  targets: 5,
                  visible: showActions
                }
              ]
            });

            console.log(
              'DataTable actualisée avec',
              this.loanPayments.length,
              'mois impayés'
            );

            // Brancher les événements sur les boutons
            this.initDataTableEventContracts();

            this.showModal('loanPaymentsModal');
          },

          error: (err) => {
            console.error('Erreur lors du chargement des contrats :', err);
          }
        });
      }



      private initDataTableEventContracts(): void {

        // Supprimer les anciennes payments
        $('#loanPaymentsTable tbody').off('click', '.delete-btn');
        $('#loanPaymentsTable tbody').off('click', '.update-btn');
        $('#loanPaymentsTable tbody').off('click', '.history-btn');

        // DELETE
        $('#loanPaymentsTable tbody').on(
          'click',
          '.delete-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const loan = this.loanPayments.find(
              c => c.publicId === publicId
            );

            if (loan) {
              this.openDeleteModal(loan);
            }
          }
        );

        // UPDATE
        $('#loanPaymentsTable tbody').on(
          'click',
          '.update-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            if (publicId) {
              this.openUpdateModal(publicId);
            }
          }
        );

        // HISTORY
        $('#loanPaymentsTable tbody').on(
          'click',
          '.history-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const loan = this.loanPayments.find(
              c => c.publicId === publicId
            );

            if (loan) {
              this.openLoanPaymentHistoryModal(loan);
            }
          }
        );
      }

      getLoanRequestsAccepted(){
        this.loanRequestService.getAcceptedLoanRequests().subscribe({
          next: (data) => this.loanRequests = data,
          error: (err) => console.log(err)
        });
      }

      openAddModal(){
        this.resetLoanPaymentForm();
        this.yearMonths = [];
        this.errorMessage = '';
        this.showModal('addLoanPaymentModal');
      }

      addLoanPayment(form: NgForm){

        if (!this.authService.isAdmin() && !this.authService.isCustomer()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        this.loanPaymentService.createLoanPayment(this.loanPayment).subscribe({
          next: () => {
            // Réinitialisation complète du formulaire
            form.resetForm();

            this.resetLoanPaymentForm();

            this.info = 'Le paiement a été enregistré avec succès.';
            this.fetchLoanPayments();
            this.showModal('infoModal');
          },
          error: (err) => {

            console.log(err);

            this.errorMessage = err.error;

          }
        });
      }

      openUpdateModal(publicId: string){
        this.loanPaymentService.findByPublicId(publicId).subscribe({
          next:data => {
            this.publicId = data.publicId;
            this.errorMessage = '';
            this.loanPayment = { ...data };
            this.getLoanRequestsAccepted();
            this.loadLoanRequestMonths(data.loanRequestId);
            this.showModal('updateLoanPaymentModal');
          },
          error: (err) => console.log(err)
        });
      }

      updLoanPayment(form: NgForm) {

        if (!this.authService.isAdmin()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        if (form.invalid) {
          return;
        }

        this.loanPaymentService.updateLoanPayment(this.loanPayment, this.publicId).subscribe({
          next: () => {
            const loanRequestId = this.loanPayment.loanRequestId!;
            this.info = 'Les informations de la carte ont été modifiées avec succès.';
            this.fetchLoanPayments();
            this.loadLoanPayments();
            // Afficher le statut mis à jour
            this.getLoanRequestById(loanRequestId);
            this.showModal('infoModal');
          },
          error: (err) => {

            console.log(err);

            this.errorMessage = err.error;

          }
        });
      }

      openLoanPaymentHistoryModal(payment: any){
        this.selectedLoanPayment = payment;
        this.loanPaymentHistory = [];
        this.historyError = '';
        this.historyLoading = true;

        this.loanPaymentService.getHistory(payment.publicId).subscribe({
          next: (history) => {
            this.loanPaymentHistory = history ?? [];
            this.historyLoading = false;
            this.showModal('loanPaymentHistoryModal');
          },
          error: (error) => {
            console.error('Erreur lors du chargement de l’historique', error);
            this.historyError = 'Impossible de charger l’historique du paiement.';
            this.historyLoading = false;
          }
        });
      }

      openloadLoanPaymentHistory(){
        this.loanPaymentService.getAllHistory().subscribe({
          next: (history) => {
            this.selectedLoanPayment = null;
            this.loanPaymentHistory = history ?? [];
            this.historyLoading = false;
            this.showModal('loanPaymentHistoryModal');
          },
          error: (error) => {
            console.error('Erreur lors du chargement de l’historique', error);
            this.historyError = 'Impossible de charger l’historique du paiement.';
            this.historyLoading = false;
          }
        });
      }

      getLoanRequestById(id: number): void {
        this.loanRequestService.getById(id).subscribe({
          next: (data) => {
            this.finished = data.finished!;
            console.log('Nouveau statut :', this.finished);
          },
          error: (err) => {
            console.error('Erreur de mise à jour du statut :', err);
          }
        });
      }

      /**
       * Ouvrir la modale d'ajout
       */
      openStatModal(): void {

        this.showModal('statModal');
      }

      private showModal(id: string) {
        $('#' + id).modal('show');
      }

      private hideModal(id: string) {
        $('#' + id).modal('hide');
      }
}
