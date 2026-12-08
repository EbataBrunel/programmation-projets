import { TitleCasePipe } from '@angular/common';
import { Component } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { CashBoxNature } from 'src/app/core/enum/CashBoxNature';
import { CashBoxType } from 'src/app/core/enum/CashBoxType';
import { CashBox } from 'src/app/core/models/CashBox';
import { AuthService } from 'src/app/services/authentication/auth.service';
import { CashBoxService } from 'src/app/services/cash-box/cash-box.service';
import { SettingService } from 'src/app/services/setting/setting.service';
import { CardService } from 'src/app/services/card/card.service';

import { DATATABLE_FR } from 'src/app/core/config/datatable-fr';
import { NgForm } from '@angular/forms';
import { SalaryPaymentService } from 'src/app/services/salary-payment/salary-payment.service';
import { LoanRequestService } from 'src/app/services/loan-request/loan-request.service';
import { LoanRequestStatistics } from 'src/app/core/models/LoanRequestStatistics';
import { CashBoxTypeCount } from 'src/app/core/models/CashBoxTypeCount';
import { CashBoxNatureCount } from 'src/app/core/models/CashBoxNatureCount';
import { RecipeCashBox } from 'src/app/core/models/RecipeCashBox';
import { CashBoxHistory } from 'src/app/core/models/CashBoxHistory';

declare var $: any;

@Component({
  selector: 'app-cashbox',
  templateUrl: './cashbox.component.html',
  styleUrls: ['./cashbox.component.css']
})
export class CashboxComponent {
  cashboxes: CashBox[] = [];
  cashBoxesTypeCount: CashBoxTypeCount[] = [];
  cashBoxesNatureCount: CashBoxNatureCount[] = [];
  cashBoxHistory: CashBoxHistory[] = [];

  recipeCashBox: RecipeCashBox | null = null;

  historyLoading = false;
  historyError = '';

  error!: string;
  errorMessage = '';

  selectedCashBox: CashBox | null = null;
  cashBoxType: CashBoxType | null = null;
  cashBoxNature: CashBoxNature | null = null;

  totalSolde = 0;
  totalSoldeRemain = 0;


  totalKeptCard = 0;

  cardTotal = 0;
  netTotal = 0;

  publicId!: string;

  statusInfo = true;

  photoPreview = '';

  dataTable: any;

  titleCasePipe = new TitleCasePipe();

  CashBoxNature = CashBoxNature;

  statistics?: LoanRequestStatistics;

  cashboxtypes = Object.values(CashBoxType);
  cashboxNatures = Object.values(CashBoxNature);
  filteredCashboxNatures: CashBoxNature[] = [];

  cashBox: CashBox = {
    cashBoxType: null,
    amount: null,
    cashBoxNature: null
  };

  setting$ = this.settingService.setting$;
  isAdmin$ = this.authService.isAdmin$;
  isSupAdmin$ = this.authService.isSupAdmin$;

  constructor(
    private titleService: Title,
    private cashboxService: CashBoxService,
    private settingService: SettingService,
    private authService: AuthService,
    private cardService: CardService,
    private paymentService: SalaryPaymentService,
    private loanRequestService: LoanRequestService
  ) {
    this.settingService.setting$.subscribe(setting => {
      if (setting?.nameApp) {
        this.titleService.setTitle(`Caisses | ${setting.nameApp}`);
      }
    });
  }

  ngOnInit(): void {
    this.fetchCashBoxType();
    this.resetCashBoxForm();
    this.getTotalRecipeCards();
  }

  private resetCashBoxForm() {
    this.cashBox = {
      cashBoxType: null,
      amount: null,
      cashBoxNature: null,
      comment: ''
    };
  }


  fetchCashBoxType(): void {


      this.cashboxService.getCountCashBoxType().subscribe({
        next: (data) => {
          this.cashBoxesTypeCount = data;

          // Détruire l'ancienne instance
          if ($.fn.DataTable.isDataTable('#cashBoxesTypeTable')) {
            $('#cashBoxesTypeTable').DataTable().destroy();
          }

          const rows = this.cashBoxesTypeCount.map(cashBox => [
              cashBox.cashBoxType,
              cashBox.cashBoxCount ?? '',
              `
                <div class="d-flex justify-content-center gap-1">

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-info detail-btn"
                    data-id="${cashBox.cashBoxType}"
                    title="Voir les détails">
                    <i class="fa fa-eye"></i>
                  </button>
                </div>
              `
          ]);

          this.dataTable = $('#cashBoxesTypeTable').DataTable({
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
            'DataTable actualisé avec',
            this.cashBoxesTypeCount.length,
            'caisses'
          );

          // Brancher les événements sur les boutons
          this.initDataTableCashBoxesType();
        },
        error: err => this.error = err.message
      });
    }

    private initDataTableCashBoxesType(): void {

      // Supprimer les anciennes cartes
      $('#cashBoxesTypeTable tbody').off('click', '.detail-btn');

      // DETAIL
      $('#cashBoxesTypeTable tbody').on(
          'click',
          '.detail-btn',
          (event: any) => {

          const cashBoxType = $(event.currentTarget).attr('data-id');

          if (!cashBoxType) {
            return;
          }

          if (cashBoxType) {
              this.openCashBoxesTypeModal(cashBoxType);
          }
        }
      );
  }

  openCashBoxesTypeModal(cashBoxType: CashBoxType){
     this.cashBoxType = cashBoxType;
     this.loadCashBoxesNature();
  }

  loadCashBoxesNature(){

      this.cashboxService.getCountCashBoxNature(this.cashBoxType!).subscribe({
        next: (data) => {
          this.cashBoxesNatureCount = data;

          // Détruire l'ancienne instance
          if ($.fn.DataTable.isDataTable('#cashBoxesNatureTable')) {
            $('#cashBoxesNatureTable').DataTable().destroy();
          }

          const rows = this.cashBoxesNatureCount.map(cashBox => {

            const actionHtml =  `
                <div class="d-flex justify-content-center gap-1">

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-info detail-btn"
                    data-id="${cashBox.cashBoxNature}"
                    title="Voir les détails">
                    <i class="fa fa-eye"></i>
                  </button>
                </div>
              `;
            return [
              cashBox.cashBoxNature ?? '',
              cashBox.cashBoxCount ?? '',
              actionHtml
            ]
          });

          this.dataTable = $('#cashBoxesNatureTable').DataTable({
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
            'DataTable actualisé avec',
            this.cashBoxesTypeCount.length,
            'Type de caisse'
          );

          // Brancher les événements sur les boutons
          this.initDataTableCashBoxTypeEvents();
          this.showModal('cashBoxesTypeModal');
          },
          error: (err) => console.log(err)
      });
    }

    private initDataTableCashBoxTypeEvents(): void {

      // Supprimer les anciennes cartes
      $('#cashBoxesNatureTable tbody').off('click', '.detail-btn');

      // DETAIL
      $('#cashBoxesNatureTable tbody').on(
          'click',
          '.detail-btn',
          (event: any) => {

          const cashBoxNature = $(event.currentTarget).attr('data-id');

          if (!cashBoxNature) {
            return;
          }

          if (cashBoxNature) {
             this.openCashBoxesNatureModal(
              cashBoxNature
            );
          }
        }
      );
    }

    openCashBoxesNatureModal(cashBoxNature: CashBoxNature){
     this.cashBoxNature = cashBoxNature;
     this.fetchCashboxes(cashBoxNature);
     this.showModal('cashBoxesModal');
    }

  /**
   * Chargement des caisses
   * + destruction de l'ancien DataTable
   * + réinitialisation après le rendu Angular
   */

  fetchCashboxes(cashBoxNature: CashBoxNature): void {
    this.cashboxService.getCashBoxesByNature(cashBoxNature).subscribe({
      next: (data: CashBox[]) => {

        this.cashboxes = data;

        // Détruire l'ancienne instance
        if ($.fn.DataTable.isDataTable('#datatablesSimple')) {
          $('#datatablesSimple').DataTable().destroy();
        }

        const rows = this.cashboxes.map(cashbox  => {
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
                  data-id="${cashbox.publicId}"
                  title="Historique">
                  <i class="fa fa-history"></i>
                </button>

                <button
                  type="button"
                  class="btn btn-sm btn-outline-info detail-btn"
                  data-id="${cashbox.publicId}"
                  title="Voir les détails">
                  <i class="fa fa-eye"></i>
                </button>

                <button
                  type="button"
                  class="btn btn-sm btn-outline-warning update-btn"
                  data-id="${cashbox.publicId}"
                  title="Modifier">
                  <i class="fa fa-pencil"></i>
                </button>

                <button
                  type="button"
                  class="btn btn-sm btn-outline-danger delete-btn"
                  data-id="${cashbox.publicId}"
                  title="Supprimer">
                  <i class="fa fa-trash"></i>
                </button>

              </div>
            `
          }else{
            actionsHtml = `
              <div class="d-flex justify-content-center gap-1">

                <button
                  type="button"
                  class="btn btn-sm btn-outline-info detail-btn"
                  data-id="${cashbox.publicId}"
                  title="Voir les détails">
                  <i class="fa fa-eye"></i>
                </button>

                <button
                  type="button"
                  class="btn btn-sm btn-outline-warning update-btn"
                  data-id="${cashbox.publicId}"
                  title="Modifier"
                  disabled>
                  <i class="fa fa-pencil"></i>
                </button>

                <button
                  type="button"
                  class="btn btn-sm btn-outline-danger delete-btn"
                  data-id="${cashbox.publicId}"
                  title="Supprimer"
                  disabled>
                  <i class="fa fa-trash"></i>
                </button>

              </div>
            `
          }
          return [
            cashbox.amount ?? '',
            cashbox.createdAt
              ? new Date(cashbox.createdAt).toLocaleDateString('fr-FR', {
                  day: '2-digit',
                  month: '2-digit',
                  year: 'numeric'
                })
              : '',
            cashbox.userName ?? '',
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
              targets: [0, 1, 3],
              className: 'text-center'
            },
            {
              targets: [2],
              className: 'text-start'
            }
          ]
        });

        console.log(
          'DataTable actualisé avec',
          this.cashboxes.length,
          'Caisses'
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
    $('#datatablesSimple tbody').off('click', '.history-btn');

    // DELETE
    $('#datatablesSimple tbody').on(
      'click',
      '.delete-btn',
      (event: any) => {

        const publicId = $(event.currentTarget).attr('data-id');

        if (!publicId) {
          return;
        }

        const cashbox = this.cashboxes.find(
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

        const cashbox = this.cashboxes.find(
          c => c.publicId === publicId
        );

        if (cashbox) {
          this.openDetailModal(cashbox);
        }
      }
    );

     // HISTORY
    $('#datatablesSimple tbody').on(
      'click',
      '.history-btn',
      (event: any) => {

        const publicId = $(event.currentTarget).attr('data-id');

        if (!publicId) {
          return;
        }

        const cashbox = this.cashboxes.find(
          c => c.publicId === publicId
        );

        if (cashbox) {
          this.openCashBoxHistory(cashbox);
        }
      }
    );
  }
  /**
   * Ouvrir la modale de suppression
   */
  openDeleteModal(cashbox: CashBox): void {
    this.selectedCashBox = cashbox;
    this.showModal('deleteModal');
  }

  /**
   * Suppression d'un client
   */
  deleteCashBox(publicId: string): void {

    if (!this.authService.isAdmin()) {
      this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
      return;
    }

    this.errorMessage = '';

    this.cashboxService.deleteCashBox(publicId).subscribe({

      next: () => {

        console.log('Caisse supprimé avec succès');

        this.hideModal('deleteModal');

        // Recharger la liste
        this.fetchCashBoxType();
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

    this.resetCashBoxForm();

    this.showModal('addCashBoxModal');
  }

  /**
   * Ajouter un client
   */
  addCashBox(form: NgForm): void {

    if (!this.authService.isAdmin()) {
      this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
      return;
    }

    this.errorMessage = '';

    this.cashboxService.addCashBox(this.cashBox).subscribe({
      next: () => {
        console.log('Caisse ajouté avec succès');

        // Réinitialisation du formulaire
        this.resetCashBoxForm();
        this.statusInfo = true;

        // Fermer le modal d'ajout
        this.hideModal('addCashBoxModal');

        // Recharger les clients depuis la base
        this.fetchCashBoxType();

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

    this.cashboxService.getCashBox(publicId).subscribe({

      next: (data) => {

        this.publicId = data.publicId!;

        // On conserve toutes les valeurs existantes
        this.cashBox = { ...data };

        // On filtre seulement les natures
        this.filterCashboxNatures();

        this.showModal('updateCashBoxModal');

      },

      error: (err) => {

        this.error = err.message;
      }

    });
  }

  /**
   * Modifier un client
   */
  updCashBox(form: NgForm): void {

    if (!this.authService.isAdmin()) {
      this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
      return;
    }

    this.errorMessage = '';

    this.cashboxService.updateCashBox(
      this.publicId,
      this.cashBox
    ).subscribe({

      next: () => {

        console.log('Caisse modifiée avec succès');

        this.statusInfo = false;

        this.hideModal('updateCashBoxModal');

        // Recharger les clients
        this.fetchCashBoxType();

        this.loadCashBoxesNature();

        this.fetchCashboxes(this.cashBox.cashBoxNature!);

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
  openDetailModal(cashbox:  CashBox): void {

    this.selectedCashBox = cashbox;

    this.showModal('detailModal');
  }

  openCashBoxHistory(cashBox: any): void {
    this.selectedCashBox = cashBox;
    this.cashBoxHistory = [];
    this.historyError = '';
    this.historyLoading = true;

    this.cashboxService.getHistory(cashBox.publicId).subscribe({
      next: (history) => {
        this.cashBoxHistory = history ?? [];
        this.historyLoading = false;
        this.showModal('cashBoxHistoryModal');
      },
      error: (error) => {
        console.error('Erreur de chargement de l’historique :', error);
        this.historyError = 'Impossible de charger l’historique de cette caisse.';
        this.historyLoading = false;
      }
    });
  }

  openCashBoxHistoryModal(): void {
    this.cashBoxHistory = [];
    this.historyError = '';
    this.historyLoading = true;

    this.cashboxService.getAllHistory().subscribe({
      next: (history) => {
        this.selectedCashBox = null;
        this.cashBoxHistory = history ?? [];
        this.historyLoading = false;
        this.showModal('cashBoxHistoryModal');
      },
      error: (error) => {
        console.error('Erreur de chargement de l’historique :', error);
        this.historyError = 'Impossible de charger l’historique de cette caisse.';
        this.historyLoading = false;
      }
    });
  }

  onCashBoxTypeChange(): void {

    // L'utilisateur vient de changer le TYPE
    // donc on demande une nouvelle NATURE
    this.cashBox.cashBoxNature = null;
    this.cashBox.comment = '';

    this.filterCashboxNatures();
  }

  onCashBoxNatureChange(): void {

    if (
      this.cashBox.cashBoxNature !== CashBoxNature.DEPOT &&
      this.cashBox.cashBoxNature !== CashBoxNature.RETRAIT &&
      this.cashBox.cashBoxNature !== CashBoxNature.AUTRE
    ) {
      this.cashBox.comment = '';
    }
  }

  private filterCashboxNatures(): void {

    if (this.cashBox.cashBoxType === CashBoxType.ENTREE) {

      this.filteredCashboxNatures = [
        CashBoxNature.AUTRE,
        CashBoxNature.DEPOT
      ];

    } else if (this.cashBox.cashBoxType === CashBoxType.SORTIE) {

      this.filteredCashboxNatures = [
        CashBoxNature.AUTRE,
        CashBoxNature.LOYER,
        CashBoxNature.ELECTRICITE,
        CashBoxNature.INTERNET,
        CashBoxNature.TELEPHONE,
        CashBoxNature.RETRAIT
      ];

    } else {

      this.filteredCashboxNatures = [];
    }
  }

  /**
   * Ouvrir la modale d'ajout
   */
  openStatModal(): void {
    this.cashboxService.getRecipeCashBox().subscribe({
      next: (res) => {
        this.recipeCashBox = res;
        this.getTotalSolde();
        this.getTotalSoldeRemain();
      }
    });

    this.cardService.getCardTotal().subscribe({
      next: (total) => {
        this.cardTotal = total;
        this.getTotalSolde();
      }
    });

    this.paymentService.sumAllNetAmount().subscribe({
      next: (total) => {
        this.netTotal = total;
        this.getTotalSolde();
        this.getTotalSoldeRemain();
      }
    });

    this.loadStatistics();
    this.showModal('statModal');
  }

  loadStatistics(): void {
    this.loanRequestService.getStatistics().subscribe({
      next: (data) => {
        this.statistics = data;
        this.getTotalSolde();
        this.getTotalSoldeRemain();
      },
      error: (error) => {
        console.error('Erreur lors du chargement des statistiques', error);
      }
    });
  }


  getTotalRecipeCards(){
    this.cardService.getRecipeByClosed().subscribe({
      next: (data) => {
        this.totalKeptCard =
          data.totalCardCloseRetrieved +
          data.totalCardClosedPendingRetrieved +
          data.totalCardInProgressRetrieved;

          this.getTotalSoldeRemain();
      },
      error: (err) => console.log(err)
    })
  }

  getTotalSolde(): void {
    this.totalSolde =
      (Number(this.cardTotal) || 0) +
      (Number(this.recipeCashBox?.totalCashBox) || 0) +
      (Number(this.statistics?.totalLoanRequest) || 0) -
      (Number(this.netTotal) || 0);
  }

  getTotalSoldeRemain(): void {
    this.totalSoldeRemain =
      (Number(this.totalKeptCard) || 0) +
      (Number(this.recipeCashBox?.totalCashBox!) || 0) +
      (Number(this.statistics?.totalLoanRequest!) || 0) -
      (Number(this.netTotal) || 0);
  }

  private showModal(id: string) {
    $('#' + id).modal('show');
  }

  private hideModal(id: string) {
    $('#' + id).modal('hide');
  }
}
