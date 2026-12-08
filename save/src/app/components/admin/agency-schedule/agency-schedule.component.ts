import { Component } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { AgencySchedule } from 'src/app/core/models/AgencySchedule';
import { AgencyScheduleService } from 'src/app/services/agency-schedule/agency-schedule.service';
import { AuthService } from 'src/app/services/authentication/auth.service';
import { SettingService } from 'src/app/services/setting/setting.service';
import { DATATABLE_FR } from 'src/app/core/config/datatable-fr';
import { NgForm } from '@angular/forms';
import { CardService } from 'src/app/services/card/card.service';
import { Card } from 'src/app/core/models/Card';

declare var $: any;

@Component({
  selector: 'app-agency-schedule',
  templateUrl: './agency-schedule.component.html',
  styleUrls: ['./agency-schedule.component.css']
})
export class AgencyScheduleComponent {
 agencySchedules: AgencySchedule[] = [];
 cards: Card[] = [];

  error!: string;
  errorMessage = '';

  selectedAgencySchedule: AgencySchedule | null = null;

  publicId!: string;

  statusInfo = true;

  withdrawnTotal = 0;

  dataTable: any;

  agencySchedule: AgencySchedule = {
    date: null,
    startTime: null,
    endTime: null
  };

  setting$ = this.settingService.setting$;
  isAdmin$ = this.authService.isAdmin$;

  constructor(
    private titleService: Title,
    private scheduleService: AgencyScheduleService,
    private settingService: SettingService,
    private authService: AuthService,
    private cardService: CardService
  ) {
    this.settingService.setting$.subscribe(setting => {
      if (setting?.nameApp) {
        this.titleService.setTitle(`Horaire | ${setting.nameApp}`);
      }
    });
  }

  ngOnInit(): void {
    this.fetchAgencySchedules();
    this.resetAgencyScheduleForm();
  }

  private resetAgencyScheduleForm() {
    this.agencySchedule = {
      date: null,
      startTime: null,
      endTime: null
    };
  }

  /**
   * Chargement des caisses
   * + destruction de l'ancien DataTable
   * + réinitialisation après le rendu Angular
   */

  fetchAgencySchedules(): void {
    this.scheduleService.getAgencySchedules().subscribe({
      next: (data: AgencySchedule[]) => {

        this.agencySchedules = data;

        // Détruire l'ancienne instance
        if ($.fn.DataTable.isDataTable('#datatablesSimple')) {
          $('#datatablesSimple').DataTable().destroy();
        }

        const rows = this.agencySchedules.map(schedule  => {
          // --------------------------------------------------
          // Actions
          // --------------------------------------------------
          const actionsHtml = `
            <div class="d-flex justify-content-center gap-1">

              <button
                type="button"
                class="btn btn-sm btn-outline-info detail-btn"
                data-id="${schedule.publicId}"
                title="Voir les détails">
                <i class="fa fa-eye"></i>
              </button>

              <button
                type="button"
                class="btn btn-sm btn-outline-warning update-btn"
                data-id="${schedule.publicId}"
                title="Modifier">
                <i class="fa fa-pencil"></i>
              </button>

              <button
                type="button"
                class="btn btn-sm btn-outline-danger delete-btn"
                data-id="${schedule.publicId}"
                title="Supprimer">
                <i class="fa fa-trash"></i>
              </button>

            </div>
          `
          return [
            schedule.date
              ? new Date(schedule.date).toLocaleDateString('fr-FR', {
                  day: '2-digit',
                  month: '2-digit',
                  year: 'numeric'
                })
              : '',
            schedule.startTime ?? '',
            schedule.endTime ?? '',
            actionsHtml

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
              targets: [0, 1, 2],
              className: 'text-start'
            },
            {
              targets: [3],
              className: 'text-center'
            }
          ]
        });

        console.log(
          'DataTable actualisé avec',
          this.agencySchedules.length,
          'clients'
        );

        // Brancher les événements sur les boutons
        this.initDataTableEvents();
      },

      error: (err) => {
        console.error('Erreur récupération clients :', err);
        this.error = err.message;
      }
    });
  }

  private initDataTableEvents(): void {

    // Supprimer les anciens événements
    $('#datatablesSimple tbody').off('click', '.delete-btn');
    $('#datatablesSimple tbody').off('click', '.update-btn');
    $('#datatablesSimple tbody').off('click', '.detail-btn');

    // DELETE
    $('#datatablesSimple tbody').on(
      'click',
      '.delete-btn',
      (event: any) => {

        const publicId = $(event.currentTarget).attr('data-id');

        if (!publicId) {
          return;
        }

        const cashbox = this.agencySchedules.find(
          c => c.publicId === publicId
        );

        if (cashbox) {
          this.openDeleteModal(cashbox);
        }
      }
    );

    // UPDATE
    $('#datatablesSimple tbody').on(
      'click',
      '.update-btn',
      (event: any) => {

        const publicId = $(event.currentTarget).attr('data-id');

        if (!publicId) {
          return;
        }

        this.openUpdateModal(publicId);
      }
    );

    // DETAIL
    $('#datatablesSimple tbody').on(
      'click',
      '.detail-btn',
      (event: any) => {

        const publicId = $(event.currentTarget).attr('data-id');

        if (!publicId) {
          return;
        }

        const schedule = this.agencySchedules.find(
          c => c.publicId === publicId
        );

        if (schedule) {
          this.openDetailModal(schedule);
        }
      }
    );
  }
  /**
   * Ouvrir la modale de suppression
   */
  openDeleteModal(schedule: AgencySchedule): void {
    this.selectedAgencySchedule = schedule;
    this.showModal('deleteModal');
  }

  /**
   * Suppression d'un client
   */
  deleteAgencySchedule(publicId: string): void {

    if (!this.authService.isAdmin()) {
      this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
      return;
    }

    this.errorMessage = '';

    this.scheduleService.deleteAgencySchedule(publicId).subscribe({

      next: () => {

        console.log('Caisse supprimé avec succès');

        this.hideModal('deleteModal');

        // Recharger la liste
        this.fetchAgencySchedules();
      },

      error: (err) => {

        console.error('Erreur suppression :', err);

        this.errorMessage = err.error || err.message;
      }

    });
  }

  /**
   * Ouvrir la modale d'ajout
   */
  openAddModal(): void {

    this.errorMessage = '';

    this.resetAgencyScheduleForm();

    this.showModal('addAgencyScheduleModal');
  }

  /**
   * Ajouter un client
   */
  addAgencySchedule(form: NgForm): void {

    if (!this.authService.isAdmin() && !this.authService.isCustomer()) {
      this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
      return;
    }

    this.errorMessage = '';

    this.scheduleService.addAgencySchedule(this.agencySchedule).subscribe({
      next: () => {
        console.log('Horaire ajouté avec succès');

        // Réinitialisation du formulaire
        this.resetAgencyScheduleForm();
        this.errorMessage = '';
        this.statusInfo = true;

        // Fermer le modal d'ajout
        this.hideModal('addAgencyScheduleModal');

        // Recharger les horaires depuis la base
        this.fetchAgencySchedules();

        // Afficher le message de succès
        setTimeout(() => {
          this.showModal('infoModal');
        }, 100);
      },

      error: (err) => {
        console.error('Erreur ajout caisse :', err);
        this.errorMessage = err.error || err.message;
      }
    });
  }

  /**
   * Ouvrir la modale de modification
   */
  openUpdateModal(publicId: string): void {

    this.errorMessage = '';

    this.scheduleService.getAgencySchedule(publicId).subscribe({

      next: (data) => {

        this.publicId = data.publicId!;

        // On conserve toutes les valeurs existantes
        this.agencySchedule = { ...data };

        // On filtre seulement les natures
        this.fetchAgencySchedules ();

        this.showModal('updateAgencyScheduleModal');

      },

      error: (err) => {

        this.error = err.message;
      }

    });
  }

  /**
   * Modifier un client
   */
  updAgencySchedule(form: NgForm): void {

    if (!this.authService.isAdmin()) {
      this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
      return;
    }

    this.errorMessage = '';

    this.scheduleService.updateAgencySchedule(
      this.publicId,
      this.agencySchedule
    ).subscribe({

      next: () => {

        console.log('Caisse modifiée avec succès');

        this.statusInfo = false;

        this.hideModal('updateAgencyScheduleModal');

        // Recharger les clients
        this.fetchAgencySchedules();

        this.showModal('infoModal');
      },

      error: (err) => {

        console.error('Erreur modification :', err);

        this.errorMessage = err.error || err.message;
      }

    });
  }

  /**
   * Ouvrir la modale de détail
   */
  openDetailModal(schedule:  AgencySchedule): void {

    this.selectedAgencySchedule = schedule;

    this.getTotalCardsPassageDate(schedule.publicId!)

    this.loadCards();
  }

  loadCards() {

    this.cardService.getCardsByAgencySchedule(this.selectedAgencySchedule?.publicId!).subscribe({

    next: (data) => {

      this.cards = data;

      // Détruire l'ancienne instance DataTable
      if ($.fn.DataTable.isDataTable('#cardsTable')) {
        $('#cardsTable').DataTable().clear().destroy();
      }

      const rows = this.cards.map(card => {

              let totalRetenu = 0;
              let totalWithdrawn= 0;

              // --------------------------------------------------
              // Statut de la carte
              // --------------------------------------------------
              let finishedHtml =  `
                <span class="card-status status-active">
                 <i class="fa fa-hourglass-half"></i>
                 En cours
                </span> `;

              let withdrawnHtml =  `
                  <span class="card-status status-active">
                      <i class="fa fa-hourglass-half"></i>
                      En cours
                  </span> `;

              if (card.closed){

                if (card.finished) {
                    // Carte clôturée
                    finishedHtml = `
                        <span class="card-status card-activate">
                            <i class="fa fa-lock"></i>
                            Terminée
                          </span>
                        `;

                    totalRetenu = card.amount! * card.maxSpaceRemove!;
                    totalWithdrawn = card.amountTotal! - totalRetenu;
                }else{
                    finishedHtml =  `
                      <span class="card-status card-abandoned">
                        <i class="fa fa-exclamation-triangle"></i>
                        Abandonnée
                      </span> `;

                      totalRetenu = (card.amount! * (card.maxSpaceRemove!  +1))
                      totalWithdrawn = card.amountTotal! - totalRetenu;
                }


                if (card.withdrawn) {
                    // Carte clôturée
                    withdrawnHtml = `
                          <span class="card-status card-activate">
                            <i class="fa fa-check-circle"></i>
                            Validé
                          </span>
                        `;
                }else{
                    withdrawnHtml =  `
                      <span class="card-status card-pending">
                        <i class="fa fa-hourglass-half"></i>
                        En attente
                      </span> `;
                }
              }else{
                if (card.finished) {
                    // Carte clôturée
                    finishedHtml = `
                        <span class="card-status card-activate">
                            <i class="fa fa-lock"></i>
                            Terminée
                          </span>
                        `;

                    totalRetenu = card.amount! * card.maxSpaceRemove!;
                    totalWithdrawn = card.amountTotal! - totalRetenu;
                }else{
                      totalRetenu = (card.amount! * (card.maxSpaceRemove!  +1))
                      totalWithdrawn = card.amountTotal! - totalRetenu;
                }


              }

            const totalWithdrawnHtml =  `
                <b class="text-success">
                 ${ totalWithdrawn }
                </b> `;

        // --------------------------------------------------
        // Ligne DataTable
        // --------------------------------------------------
        return [
            card.number ?? '',
            card.amount ?? '',
            card.amountTotal ?? '',
            totalRetenu  ?? '',
            finishedHtml,
            withdrawnHtml,
            totalWithdrawnHtml
        ];
      });

      // --------------------------------------------------
      // Initialisation DataTable
      // --------------------------------------------------
      this.dataTable = $('#cardsTable').DataTable({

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
        this.cards.length,
        'cartes'
      );

        this.showModal('cardsModal');
      },

      error: (err) => {
        console.error('Erreur lors du chargement des cartes :', err);
      }
    });
  }

  getTotalCardsPassageDate(publicId: string){
    this.cardService.getTotalPassageDate(publicId).subscribe({
      next: (total) => {
        this.withdrawnTotal = total;
      },
      error: err => this.error = err.message
    })
  }


  private showModal(id: string) {
    $('#' + id).modal('show');
  }

  private hideModal(id: string) {
    $('#' + id).modal('hide');
  }
}
