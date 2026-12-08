import { Component } from '@angular/core';
import { Report } from 'src/app/core/models/Report';
import { ReportType } from 'src/app/core/enum/ReportType';
import { UserReportCount } from 'src/app/core/models/UserReportCount';
import { Title } from '@angular/platform-browser';
import { ReportService } from 'src/app/services/report/report.service';
import { SettingService } from 'src/app/services/setting/setting.service';
import { AuthService } from 'src/app/services/authentication/auth.service';
import { DATATABLE_FR } from 'src/app/core/config/datatable-fr';
import { NgForm } from '@angular/forms';

declare var $: any;

@Component({
  selector: 'app-report',
  templateUrl: './report.component.html',
  styleUrls: ['./report.component.css']
})
export class ReportComponent {
      reports: Report[] = [];
      reportsDate: Report[] = [];
      usersCount: UserReportCount[] = [];


      selectedReport: Report | null = null;
      reportType = ReportType;

      error: string = '';
      errorMessage = '';
      date!: string|null;
      month!: number|null;

      publicId: any;

      userName!: string;
      numCard!: string;

      types = Object.values(ReportType);

      dataTable: any;

      currentUserId!: number;
      currentUserLastName!: string;
      currentUserFirstName!: string;

      report : Report = {
        userId: 0,
        reportType: null,
        summary: '',
        date: ''
      };

      statusInfo = true;

      setting$ = this.settingService.setting$;
      isAdmin$ = this.authService.isAdmin$;
      isSupAdmin$ = this.authService.isSupAdmin$

      constructor(
        private titleService: Title,
        private reportService: ReportService,
        private settingService: SettingService,
        private authService: AuthService
      ) {
        this.settingService.setting$.subscribe(setting => {
          if (setting?.nameApp) {
            this.titleService.setTitle(`Rapport | ${setting.nameApp}`);
          }
        });
      }

      ngOnInit(): void {
        this.fetchReports();
        this.resetReportForm();
      }

      private resetReportForm() {
        this.report = {
          userId: 0,
          reportType: null,
          summary: '',
          date: ''
        };
      }

      openDeleteModal(report: Report){
        this.selectedReport = report;
        this.showModal('deleteModal');

      }

      openDetailModal(report: Report){
        this.selectedReport = report;
        this.showModal('detailModal');
      }

      openStatReport(){
        this.date = null;
        this.showModal('statModal');
      }

      onDateChange(card: globalThis.Event) {

          this.month = null;

          const value = (card.target as HTMLSelectElement).value;

          if (value !== null) {

            this.date = value;

            this.loadReportsByDate(this.date);

          } else {
            this.date = null;
          }
      }


      loadReportsByDate(date: string): void {

        this.reportService.getReportsByDate(date)
          .subscribe({
            next: (data) => {
              this.reportsDate = data;
            },
            error: (error) => {
              console.error('Erreur lors du chargement des rapports', error);
            }
          });
      }


      deleteReport(publicId: string){

        if (!this.authService.isAdmin()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        this.reportService.delete(publicId).subscribe({
          next: ()=>{
              this.hideModal('deleteModal')

              // Mise à jour du tableau principal
              this.fetchReports();

              // Rchargement les cartes
              this.loadReports();
          },
          error: err => this.error = err.message
        });
      }

      fetchReports(): void {

        this.reportService.getReportGroupedByUser().subscribe({
          next: (data) => {
            this.usersCount = data;

            // Détruire l'ancienne instance
            if ($.fn.DataTable.isDataTable('#datatablesSimple')) {
              $('#datatablesSimple').DataTable().destroy();
            }

            const rows = this.usersCount.map(user => {
              const actionHtml = `
                <div class="d-flex justify-content-center gap-1">

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-info detail-btn"
                    data-id="${user.userPublicId}"
                    title="Voir les détails">
                    <i class="fa fa-eye"></i>
                  </button>
                </div>
              `
              return [
              `${user.userLastName ?? ''} ${user.userFirstname ?? ''}`.trim(),
                user.countReport ?? '',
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
                              targets: [1, 2],
                              className: 'text-start'
                          }
                      ]
            });

            console.log(
              'DataTable actualisé avec',
              this.usersCount.length,
              'utilisateurs'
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

            const userCount = this.usersCount.find(
              c => c.userPublicId === publicId
            );

            if (userCount) {
              this.openReportsModal(userCount?.userId, userCount?.userLastName, userCount?.userFirstname);
            }
          }
        );
      }

      openReportsModal(userId: number, userLastName: string, userFirstName: string){

        this.currentUserId = userId;
        this.currentUserLastName = userLastName;
        this.currentUserFirstName = userFirstName;

        this.loadReports();

      }

      loadReports() {

        this.userName = `${this.currentUserLastName ?? ''} ${this.currentUserFirstName ?? ''}`.trim();

        this.reportService.getReportsByUser(this.currentUserId).subscribe({

          next: (data) => {

            this.reports = data;

            // Détruire l'ancienne instance DataTable
            if ($.fn.DataTable.isDataTable('reportsTable')) {
              $('#reportsTable').DataTable().clear().destroy();
            }

            const rows = this.reports.map(report => {

              // --------------------------------------------------
              // Statut du paiement
              // --------------------------------------------------
              let typeHtml =  `
                  <span class="card-status status-active">
                    <i class="fa fa-user"></i>
                    Individuel
                  </span> `;

              if (report.reportType == this.reportType.ENSEMBLE){
                typeHtml =  `
                  <span class="card-status card-activate">
                    <i class="fa fa-users"></i>
                    Ensemble
                  </span> `;
              }

              // --------------------------------------------------
              // Actions
              // --------------------------------------------------
              const actionsHtml = `
                <div class="d-flex justify-content-center gap-1">

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-info detail-btn"
                    data-id="${report.publicId}"
                    title="Détail">
                    <i class="fa fa-eye"></i>
                  </button>


                  <button
                    type="button"
                    class="btn btn-sm btn-outline-warning update-btn"
                    data-id="${report.publicId}"
                    title="Modifier">
                    <i class="fa fa-pencil"></i>
                  </button>

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-danger delete-btn"
                    data-id="${report.publicId}"
                    title="Supprimer">
                    <i class="fa fa-trash"></i>
                  </button>

                </div>
              `;

              // --------------------------------------------------
              // Ligne DataTable
              // --------------------------------------------------
              return [
                typeHtml,
                report.date
                  ? new Date(report.date).toLocaleDateString('fr-FR', {
                    day: '2-digit',
                    month: '2-digit',
                    year: 'numeric'
                  })
                : '',
                report.date
                  ? new Date(report.createdAt!).toLocaleDateString('fr-FR', {
                    day: '2-digit',
                    month: '2-digit',
                    year: 'numeric',
                    hour: '2-digit',
                    minute: '2-digit'
                  })
                : '',
                actionsHtml
              ];
            });

            // --------------------------------------------------
            // Initialisation DataTable
            // --------------------------------------------------
            this.dataTable = $('#reportsTable').DataTable({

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
              this.reports.length,
              'reports'
            );

            // Brancher les événements sur les boutons
            this.initDataTableReports();

            this.showModal('reportsModal');
          },

          error: (err) => {
            console.error('Erreur lors du chargement des rapports :', err);
          }
        });
      }



      private initDataTableReports(): void {

        // Supprimer les anciennes payments
        $('#reportsTable tbody').off('click', '.detail-btn');
        $('#reportsTable tbody').off('click', '.delete-btn');
        $('#reportsTable tbody').off('click', '.update-btn');


        // DETAIL
        $('#reportsTable tbody').on(
          'click',
          '.detail-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const repport = this.reports.find(
              c => c.publicId === publicId
            );

            if (repport) {
              this.openDetailModal(repport);
            }
          }
        );

        // DELETE
        $('#reportsTable tbody').on(
          'click',
          '.delete-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const payment = this.reports.find(
              c => c.publicId === publicId
            );

            if (payment) {
              this.openDeleteModal(payment);
            }
          }
        );

        // DELETE
        $('#reportsTable tbody').on(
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
      }

      openAddModal(){
        this.resetReportForm();
        this.errorMessage = '';
        this.showModal('addReportModal');
      }

      addReport(form: NgForm){

        if (!this.authService.isAdmin() && !this.authService.isCustomer()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        this.reportService.createReport(this.report).subscribe({
          next: () => {
            // Réinitialisation complète du formulaire
            form.resetForm();

            this.resetReportForm();

            this.statusInfo = true;
            this.fetchReports();
            this.showModal('infoModal');
          },
          error: (err) => {

            console.log(err);

            this.errorMessage = err.error;

          }
        });
      }

      openUpdateModal(publicId: string){
        this.reportService.getReportByPublicId(publicId).subscribe({
          next:data => {
            this.publicId = data.publicId;
            this.errorMessage = '';
            this.report = { ...data };
            this.showModal('updateReportModal');
          },
          error: (err) => console.log(err)
        });
      }

      updReport(form: NgForm) {

        if (!this.authService.isAdmin()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        if (form.invalid) {
          return;
        }

        this.reportService.updateReport(this.publicId, this.report).subscribe({
          next: () => {
            this.statusInfo = false;
            this.fetchReports();
            this.loadReports();
            this.showModal('infoModal');
          },
          error: (err) => {

            console.log(err);

            this.errorMessage = err.error;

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
