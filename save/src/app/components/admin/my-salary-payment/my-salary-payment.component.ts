import { Component } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { DATATABLE_FR } from 'src/app/core/config/datatable-fr';
import { SalaryPaymentStatus } from 'src/app/core/enum/SalaryPaymentStatus';
import { SalaryPayment } from 'src/app/core/models/SalaryPayment';
import { SalaryPaymentService } from 'src/app/services/salary-payment/salary-payment.service';
import { SettingService } from 'src/app/services/setting/setting.service';

declare var $: any;

@Component({
  selector: 'app-my-salary-payment',
  templateUrl: './my-salary-payment.component.html',
  styleUrls: ['./my-salary-payment.component.css']
})
export class MySalaryPaymentComponent {

    payments: SalaryPayment[] = [];

    dataTable: any;

    SalaryPaymentStatus = SalaryPaymentStatus;

    setting$ = this.settingService.setting$;

    constructor(
      private titleService: Title,
      private settingService: SettingService,
      private paymentService: SalaryPaymentService
    ){
      this.settingService.setting$.subscribe(setting => {
          if (setting?.nameApp) {
            this.titleService.setTitle(`Mes paiments | ${setting.nameApp}`);
          }
      });
    }

    ngOnInit(): void {
      this.loadSalaryPayments();
    }

    loadSalaryPayments() {

        this.paymentService.findPaymentsByUser().subscribe({

          next: (data) => {

            this.payments = data;

            // Détruire l'ancienne instance DataTable
            if ($.fn.DataTable.isDataTable('#paymentsTable')) {
              $('#paymentsTable').DataTable().clear().destroy();
            }

            const rows = this.payments.map(payment => {

              // --------------------------------------------------
              // Télécharger le pdf
              // --------------------------------------------------
              let pdfHtml =  `
                <button
                  type="button"
                  class="btn btn-sm btn-outline-dark download-btn"
                      data-id="${payment.publicId}">
                        <i class="fa fa-download"></i>
                </button>`;


              // --------------------------------------------------
              // Statut du paiement
              // --------------------------------------------------
              let statutHtml =  `
                  <span class="card-status status-active">
                    <i class="fa fa-hourglass-half"></i>
                    En attente
                  </span> `;

              if (payment.status == SalaryPaymentStatus.PAID){
                statutHtml =  `
                  <span class="card-status card-activate">
                    <i class="fa fa-check-circle"></i>
                    Payé
                  </span> `;
              }
              if( payment.status == SalaryPaymentStatus.CANCELLED){
                statutHtml =  `
                  <span class="card-status status-closed">
                    <i class="fa fa-lock"></i>
                    Annulé
                  </span> `;
              }

              // --------------------------------------------------
              // NET du salaire
              // --------------------------------------------------
              let netAmountHtml =  `
                <span class="card-status status-active">
                 ${payment.netAmount}
                </span> `;

              // --------------------------------------------------
              // Ligne DataTable
              // --------------------------------------------------
              return [
                payment.salaryMonth ?? '',
                payment.grossAmount ?? '',
                netAmountHtml,
                payment.paymentDate
                  ? new Date(payment.paymentDate).toLocaleDateString('fr-FR', {
                    day: '2-digit',
                    month: '2-digit',
                    year: 'numeric',
                    hour: '2-digit',
                    minute: '2-digit'
                  })
                : '',
                statutHtml,
                pdfHtml,
              ];
            });

            // --------------------------------------------------
            // Initialisation DataTable
            // --------------------------------------------------
            this.dataTable = $('#paymentsTable').DataTable({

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
              this.payments.length,
              'paiements'
            );

            // Brancher les événements sur les boutons
            this.initDataTableEventPayments();

          },

          error: (err) => {
            console.error('Erreur lors du chargement des paiements :', err);
          }
        });
    }

    private initDataTableEventPayments(): void {

        // Supprimer les anciennes payments
        $('#paymentsTable tbody').off('click', '.download-btn');

        // DOWNLOAD
        $('#paymentsTable tbody').on(
          'click',
          '.download-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            this.downloadPdf(publicId);
          }
        );
    }

    downloadPdf(paymentPublicId: string) {

        this.paymentService.downloadPdfSalary(paymentPublicId).subscribe(blob => {

          const url = window.URL.createObjectURL(blob);

          const a = document.createElement('a');

          a.href = url;

          a.download = 'payment.pdf';

          a.click();

          window.URL.revokeObjectURL(url);

        });

    }
}
