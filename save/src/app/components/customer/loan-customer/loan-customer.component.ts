import { Component } from '@angular/core';
import { NgForm } from '@angular/forms';
import { Title } from '@angular/platform-browser';
import { DATATABLE_FR } from 'src/app/core/config/datatable-fr';
import { LoanRequestStatus } from 'src/app/core/enum/LoanRequestStatus';
import { LoanPayment } from 'src/app/core/models/LoanPayment';
import { LoanRequest } from 'src/app/core/models/LoanRequest';
import { CustomerService } from 'src/app/services/customer/customer.service';
import { LoanPaymentService } from 'src/app/services/loan-payment/loan-payment.service';
import { LoanRequestService } from 'src/app/services/loan-request/loan-request.service';
import { SettingService } from 'src/app/services/setting/setting.service';

declare var $: any;

@Component({
  selector: 'app-loan-customer',
  templateUrl: './loan-customer.component.html',
  styleUrls: ['./loan-customer.component.css']
})
export class LoanCustomerComponent {

      loanRequests: LoanRequest[] = [];

      loanPayments: LoanPayment[] = [];

      selectedLoanRequest: LoanRequest | null = null;

      error: string = '';
      errorMessage = '';

      canRequestLoan = false;

      request = LoanRequestStatus;

      publicId: any;

      dataTable: any;

      laonRequest : LoanRequest = {
        customerId: 0,
        amount: null,
        durationMonths: 1,
        reason: ''
      };

      info = '';

      setting$ = this.settingService.setting$;
      customer$ = this.customerService.customer$;

      constructor(
        private titleService: Title,
        private loanService: LoanRequestService,
        private loanRequestService: LoanRequestService,
        private loanPaymentService: LoanPaymentService,
        private settingService: SettingService,
        private customerService: CustomerService
      ) {
        this.settingService.setting$.subscribe(setting => {
          if (setting?.nameApp) {
            this.titleService.setTitle(`Prêts | ${setting.nameApp}`);
          }
        });
      }

      ngOnInit(): void {
        this.fetchLoanRequests();
        this.resetLoanRequestForm();
        this.checkCanRequestLoan();
      }

      private resetLoanRequestForm() {
        this.laonRequest = {
          customerId: 0,
          amount: null,
          durationMonths: 1,
          reason: ''
        };
      }

      openPaymentModal(request: LoanRequest){
        this.selectedLoanRequest = request;
        this.loanPaymentService.findByLoanRequestCustomer(request.id!).subscribe({
          next: (data) => {
            this.loanPayments = data;
            this.showModal('loanPaymentsModal')
          },
          error: err => this.error = err.message
        })
      }

      openCancelModal(request: LoanRequest){
        this.selectedLoanRequest = request;
        this.showModal('cancelModal');

      }

      openDetailModal(request: LoanRequest){
        this.selectedLoanRequest = request;
        this.showModal('detailModal');
      }

      cancelLoanRequest(publicId: string){

        this.loanService.cancelLoanRequestStatus(publicId).subscribe({
          next: ()=>{
              this.hideModal('cancelModal')
              // Mise à jour du tableau principal
              this.fetchLoanRequests();
              this.info = 'Demande annulée avec succès';
              this.showModal('infoModal');
          },
          error: err => this.error = err.message
        });
      }

      fetchLoanRequests() {
        this.customer$.subscribe({
          next: (customer) => {

            if (!customer || !customer.publicId) {
              console.error('Aucun client connecté.');
              return;
            }

            const customerId = customer.id;

            console.log('ID du currentCustomer connecté :', customerId);

            this.loanService.getByCustomer(customerId!).subscribe({

              next: (data) => {

                this.loanRequests = data;

                // Détruire l'ancienne instance DataTable
                if ($.fn.DataTable.isDataTable('loansTable')) {
                  $('#loansTable').DataTable().clear().destroy();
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
                  let statusHtml =  `
                      <span class="card-status status-active">
                        <i class="fa fa-hourglass-half"></i>
                        En attente
                      </span> `;

                  if (loanRequest.status == this.request.ANNULEE){
                    statusHtml =  `
                      <span class="card-status status-closed">
                        <i class="fa fa-remove"></i>
                        Annulée
                      </span> `;
                  }
                  if (loanRequest.status == this.request.EN_ETUDE){
                    statusHtml =  `
                      <span class="card-status card-activate">
                        <i class="fa fa-refresh"></i>
                        En étude
                      </span> `;
                  }
                  if (loanRequest.status == this.request.REFUSEE){
                    statusHtml =  `
                      <span class="card-status card-abandoned">
                        <i class="fa fa-minus-circle"></i>
                        Réfussée
                      </span> `;
                  }
                  if (loanRequest.status == this.request.ACCEPTEE){
                    statusHtml =  `
                      <span class="card-status card-activate">
                        <i class="fa fa-check-circle"></i>
                        Acceptée
                      </span> `;
                  }

                  // --------------------------------------------------
                  // Actions
                  // --------------------------------------------------
                  let actionsHtml = `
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
                          class="btn btn-sm btn-outline-danger cancel-btn"
                          data-id="${loanRequest.publicId}"
                          title="Annuler">
                          <i class="fa fa-remove"></i>
                        </button>

                    </div>
                  `;

                  let paymentHtml = ``;
                  if (loanRequest.status === LoanRequestStatus.ACCEPTEE){
                      paymentHtml = `
                      <div class="d-flex justify-content-center gap-1">

                        <button
                          type="button"
                          class="btn btn-sm btn-outline-primary payment-btn"
                          data-id="${loanRequest.publicId}"
                          title="Détail">
                          <i class="fa fa-money-bill-wave"></i>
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
                    }

                  if (loanRequest.status === LoanRequestStatus.ANNULEE
                    || loanRequest.status === LoanRequestStatus.ACCEPTEE
                    || loanRequest.status === LoanRequestStatus.REFUSEE){
                      actionsHtml = `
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
                          class="btn btn-sm btn-outline-danger cancel-btn"
                          data-id="${loanRequest.publicId}"
                          title="Annuler"
                          disabled>
                          <i class="fa fa-remove"></i>
                        </button>

                      </div>
                    `;
                    }
                  // --------------------------------------------------
                  // Ligne DataTable
                  // --------------------------------------------------
                  return [
                    loanRequest.amount,
                    loanRequest.durationMonths ?? '',
                    loanRequest.createdAt
                      ? new Date(loanRequest.createdAt!).toLocaleDateString('fr-FR', {
                        day: '2-digit',
                        month: '2-digit',
                        year: 'numeric',
                        hour: '2-digit',
                        minute: '2-digit'
                      })
                    : '',
                    finsihedHtml,
                    statusHtml,
                    paymentHtml,
                    actionsHtml
                  ];
                });

                // --------------------------------------------------
                // Initialisation DataTable
                // --------------------------------------------------
                this.dataTable = $('#loansTable').DataTable({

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
                  'reports'
                );

                // Brancher les événements sur les boutons
                this.initDataTableReports();

                this.showModal('laonsModal');
              },

              error: (err) => {
                console.error('Erreur lors du chargement des rapports :', err);
              }
            });
         },

          error: err => {
            console.error('Erreur récupération client :', err);
          }
        });
      }



      private initDataTableReports(): void {

        // Gestion des commandes
        $('#loansTable tbody').off('click', '.pdf-btn');
        $('#loansTable tbody').off('click', '.payment-btn');
        $('#loansTable tbody').off('click', '.detail-btn');
        $('#loansTable tbody').off('click', '.cancel-btn');

        // PAYMENT
        $('#loansTable tbody').on(
          'click',
          '.payment-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const loan = this.loanRequests.find(
              c => c.publicId === publicId
            );

            if (loan) {
              this.openPaymentModal(loan);
            }
          }
        );

        // PAYMENT
        $('#loansTable tbody').on(
          'click',
          '.pdf-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const loan = this.loanRequests.find(
              c => c.publicId === publicId
            );

            if (loan) {
              this.downloadPdf(loan.publicId!);
            }
          }
        );


        // DETAIL
        $('#loansTable tbody').on(
          'click',
          '.detail-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const repport = this.loanRequests.find(
              c => c.publicId === publicId
            );

            if (repport) {
              this.openDetailModal(repport);
            }
          }
        );

        // DELETE
        $('#loansTable tbody').on(
          'click',
          '.cancel-btn',
          (event: any) => {

           const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }
            const repport = this.loanRequests.find(
              c => c.publicId === publicId
            );
            if (repport) {
              this.openCancelModal(repport);
            }
          }
        );
      }

      openAddModal(){
        this.resetLoanRequestForm();
        this.errorMessage = '';
        this.showModal('addLoanRequestModal');
      }

      addLoanRequest(form: NgForm){

         this.customer$.subscribe({
          next: (customer) => {

            if (!customer || !customer.publicId) {
              console.error('Aucun client connecté.');
              return;
            }

            const customerId = customer.id;

            console.log('ID du currentCustomer connecté :', customerId);

            this.laonRequest.customerId = customerId!;

            this.loanService.create(this.laonRequest).subscribe({
              next: () => {
                // Réinitialisation complète du formulaire
                form.resetForm();

                this.resetLoanRequestForm();

                this.hideModal('addLoanRequestModal');

                this.info = 'Les informations de la demande de prêt ont été envoyées avec succès.';
                this.checkCanRequestLoan();
                this.fetchLoanRequests();
                this.showModal('infoModal');
              },
              error: (err) => {

                console.log(err);

                this.errorMessage = err.error;

              }
            });

          },
          error: err => {
            console.error('Erreur récupération client :', err);
          }
        });
      }

      getRemainingAmount(): number {
        const totalAmount = this.selectedLoanRequest?.totalAmount ?? 0;
        const totalPayment = this.selectedLoanRequest?.totalPayment ?? 0;

        return Math.max(0, totalAmount - totalPayment);
      }

      checkCanRequestLoan(): void {
         this.customer$.subscribe({
          next: (customer) => {

            if (!customer || !customer.publicId) {
              console.error('Aucun client connecté.');
              return;
            }

            const customerId = customer.id;

            this.loanService.canCustomerRequestLoan(customerId!).subscribe({
              next: (canRequest) => {
                this.canRequestLoan = canRequest;
              },
              error: (error) => {
                console.error(
                  'Erreur lors de la vérification du prêt',
                  error
                );

                this.canRequestLoan = false;
              }
            });
          }
        })
      }


      downloadPdf(loanRequestPublicId: string) {

        this.loanRequestService.downloadPdfLoanRequestCustomer(loanRequestPublicId).subscribe(blob => {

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
