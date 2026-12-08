import { Component } from '@angular/core';
import { FormGroup, Validators, FormBuilder } from '@angular/forms';
import { Title } from '@angular/platform-browser';
import { NgForm } from '@angular/forms';
import { Card } from 'src/app/core/models/Card';
import { CardCountByYear } from 'src/app/core/models/CardCountByYear';
import { Customer } from 'src/app/core/models/Customer';
import { CustomerCount } from 'src/app/core/models/CustomerCount';
import { Deposit } from 'src/app/core/models/Deposit';
import { User } from 'src/app/core/models/User';
import { TableDeposit } from 'src/app/core/models/TableDeposit';
import { AuthService } from 'src/app/services/authentication/auth.service';
import { CardService } from 'src/app/services/card/card.service';
import { CustomerService } from 'src/app/services/customer/customer.service';
import { DepositService } from 'src/app/services/deposit/deposit.service';
import { SettingService } from 'src/app/services/setting/setting.service';
import { UserService } from 'src/app/services/user/user.service';

import { DATATABLE_FR } from 'src/app/core/config/datatable-fr';
import { PasswordRequest } from 'src/app/core/models/PasswordRequest';
import { ClosedCount } from 'src/app/core/models/ClosedCount';
import { Recipe } from 'src/app/core/models/Recipe';
import { CardHistory } from 'src/app/core/models/CardHistory';

declare var $: any;

@Component({
  selector: 'app-card',
  templateUrl: './card.component.html',
  styleUrls: ['./card.component.css']
})
export class CardComponent {
      cards: Card[] = [];
      cardsStat: Card[] = [];
      deposits: Deposit[] = [];
      customers: Customer[] = [];
      customersCount: CustomerCount[] = [];
      countCardClosed: ClosedCount[] = [];
      countCardFinished: ClosedCount[] = [];
      users: User[] = [];
      cardsByYear: CardCountByYear[] = [];
      tableDeposits: TableDeposit[] = [];
      recipe: Recipe | null = null;
      months = [
        { key: 1, value: 'Janvier' },
        { key: 2, value: 'Février' },
        { key: 3, value: 'Mars' },
        { key: 4, value: 'Avril' },
        { key: 5, value: 'Mai' },
        { key: 6, value: 'Juin' },
        { key: 7, value: 'Juillet' },
        { key: 8, value: 'Août' },
        { key: 9, value: 'Septembre' },
        { key: 10, value: 'Octobre' },
        { key: 11, value: 'Novembre' },
        { key: 12, value: 'Décembre' }
      ];


      cardHistory: CardHistory[] = [];
      historyLoading = false;
      historyError = '';

      selectedCard: Card | null = null;

      error: string = '';
      errorMessage = '';
      year!: number|null;
      month!: number|null;

      passwordForm!: FormGroup;

      isVerifyingPassword = false;
      passwordVerified = false;
      showPassword: boolean = false;
      passwordError = '';

      customerName!: string;
      numCard!: string;

      amountTotal = 0;
      withdrawnTotal = 0;
      cardTotal = 0;
      amountTotalClosed = 0;
      totalAmountCustomerClosed = 0;

      dataTable: any;

      currentCustomerId!: number;
      currentCustomerLastName!: string;
      currentCustomerFirstName!: string;

      card: Card = {
        amount: null,
        firstDeposit: null,
        customerId: 0
      };

      statusInfo = true;

      setting$ = this.settingService.setting$;
      isAdmin$ = this.authService.isAdmin$;
      isSupAdmin$ = this.authService.isSupAdmin$

      constructor(
        private titleService: Title,
        private fb: FormBuilder,
        private depositService: DepositService,
        private cardService: CardService,
        private customerService: CustomerService,
        private userService: UserService,
        private settingService: SettingService,
        private authService: AuthService
      ) {
        this.settingService.setting$.subscribe(setting => {
          if (setting?.nameApp) {
            this.titleService.setTitle(`Cartes | ${setting.nameApp}`);
          }
        });
      }

      ngOnInit(): void {
        this.fetchCards();
        this.getCustomers();
        this.getUsers();
        this.loadCardsByYearCount();
        this.getCountCardsByClosed();
        this. getCountCardsByFinished();
        this.resetCardForm();
        this.initPassword();
        this.getTotalRecipeCards();
      }

      private resetCardForm() {
        this.card = {
          amount: null,
          firstDeposit: null,
          customerId: 0
        };
      }

      initPassword(){
        this.passwordForm = this.fb.group({
          password: ['', [
            Validators.required,
            Validators.minLength(1)
          ]]
        });
      }

      openViewModal(card: Card){
        this.selectedCard = card;
        this.depositService.getTableDeposit(card).subscribe({
          next: (data) => {
              this.tableDeposits = data;
              this.showModal('viewModal');
            },
            error: (error) => {
              console.error('Erreur lors du chargement des tables', error);
            }
        })
      }

      openHistoryModal(card: Card){
        this.selectedCard = card;
        this.cardHistory = [];
        this.historyError = '';
        this.historyLoading = true;

        this.cardService.getCardHistory(card.id!).subscribe({
          next: (history) => {
            this.cardHistory = history ?? [];
            this.historyLoading = false;
            this.showModal('historyModal');
          },
          error: (error) => {
            console.error('Erreur historique :', error);
            this.historyError = "Impossible de charger l'historique.";
            this.historyLoading = false;
          }
        });
      }

      openAllHistoryModal(){

        this.cardHistory = [];
        this.historyError = '';
        this.historyLoading = true;

        this.cardService.getAllCardHistory().subscribe({
          next: (history) => {
             this.selectedCard = null;
            this.cardHistory = history ?? [];
            this.historyLoading = false;
            this.showModal('historyModal');
          },
          error: (error) => {
            console.error('Erreur historique :', error);
            this.historyError = "Impossible de charger l'historique.";
            this.historyLoading = false;
          }
        });
      }

      getCountCardsByClosed(){
        this.cardService.getCountCardsByClosed().subscribe({
          next: (data) => {
            this.countCardClosed = data;
          },
          error: err => this.error = err.message
        })
      }

      getCountCardsByFinished(){
        this.cardService.getCountCardsByFinished().subscribe({
          next: (data) => {
            this.countCardFinished = data;
          },
          error: err => this.error = err.message
        })
      }

      openDeleteModal(card: Card){
        this.selectedCard = card;
        this.showModal('deleteModal');

      }

      openDetailModal(card: Card){
        this.selectedCard = card;
        this.showModal('detailModal');
      }

      openStatCard(){
        this.year = null;
        this.showModal('statModal');
      }

      onYearChange(card: globalThis.Event) {

          this.month = null;

          const value = (card.target as HTMLSelectElement).value;

          if (value !== null) {

            this.year = Number(value);

            this.loadCardsByYear(this.year)

          } else {
            this.year = 0;
          }
      }

      onMonthChange(event: globalThis.Event) {

          const value = (event.target as HTMLSelectElement).value;

          if (value !== null) {

            this.month = Number(value);

            this.loadCardsByMonth(this.year!, this.month)

          } else {
            this.year = 0;
          }
      }

      loadCardsByYear(year: number): void {

        this.cardService.getCardsByYear(year)
          .subscribe({
            next: (data) => {
              this.cardsStat = data;
            },
            error: (error) => {
              console.error('Erreur lors du chargement des cartes', error);
            }
          });
      }

      loadCardsByMonth(year: number, month: number): void {

        this.cardService.getCardsByMonth(year, month)
          .subscribe({
            next: (data) => {
              this.cardsStat = data;
            },
            error: (error) => {
              console.error('Erreur lors du chargement des cartes', error);
            }
          });
      }

      loadCardsByYearCount(): void {
        this.cardService.countCardsByYear().subscribe({
          next: (data) => {
            this.cardsByYear = data;
          },
          error: (error) => {
            console.error(
              'Erreur lors du chargement des statistiques',
              error
            );
          }
        });
      }

      deleteCard(publicId: string){

        if (!this.authService.isAdmin()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        this.cardService.deleteCard(publicId).subscribe({
          next: ()=>{
              this.hideModal('deleteModal')

              // Mise à jour du tableau principal
              this.fetchCards();

              // Rchargement les cartes
              this.loadCards();
          },
          error: err => this.error = err.message
        });
      }

      updateClosedCard(publicId: string){

        if (!this.authService.isAdmin() && !this.authService.isCustomer()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        this.cardService.updateClosedCard(publicId).subscribe({
          next: ()=>{

              this.hideModal('closedModal');

              // Mise à jour du tableau principal
              this.fetchCards();

              // Rchargement les évènements
              this.loadCards();
            },
          error: err => this.error = err.message
        });
      }

      fetchCards(): void {

        this.cardService.getCountCardsByCustomer().subscribe({
          next: (data) => {
            this.customersCount = data;

            // Détruire l'ancienne instance
            if ($.fn.DataTable.isDataTable('#datatablesSimple')) {
              $('#datatablesSimple').DataTable().destroy();
            }

            const rows = this.customersCount.map(customer => [
              `${customer.customerLastName ?? ''} ${customer.customerFirstName ?? ''}`.trim(),
              customer.total ?? '',
            `
                <div class="d-flex justify-content-center gap-1">

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-info detail-btn"
                    data-id="${customer.publicId}"
                    title="Voir les détails">
                    <i class="fa fa-eye"></i>
                  </button>
                </div>
              `
            ]);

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
                            targets: [0, 1],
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
              this.customers.length,
              'clients'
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
              c => c.publicId === publicId
            );

            if (customerCount) {
              this.openCardsModal(customerCount?.id, customerCount?.customerLastName, customerCount?.customerFirstName);
            }
          }
        );
      }

      openCardsModal(customerId: number, customerLastName: string, customerFirstName: string){

        this.currentCustomerId = customerId;
        this.currentCustomerLastName = customerLastName;
        this.currentCustomerFirstName = customerFirstName;

        this.finTotalAmountCustomerClosedCards(customerId);

        this.loadCards();

      }

      loadCards() {

        this.customerName = `${this.currentCustomerLastName ?? ''} ${this.currentCustomerFirstName ?? ''}`.trim();

        this.cardService.findCardsByCustomerId(this.currentCustomerId).subscribe({

          next: (data) => {

            this.cards = data;

            // Détruire l'ancienne instance DataTable
            if ($.fn.DataTable.isDataTable('#cardsTable')) {
              $('#cardsTable').DataTable().clear().destroy();
            }

            const rows = this.cards.map(card => {

              // --------------------------------------------------
              // Statut de la carte
              // --------------------------------------------------
              let finishedHtml =  `
                <span class="card-status status-active">
                 <i class="fa fa-hourglass-half"></i>
                 En cours
                </span> `;

              let closedHtml =  `
                  <span class="card-status status-active">
                    <i class="fa fa-hourglass-half"></i>
                    En cours
                  </span> `;

              let withdrawnHtml =  `
                  <span class="card-status status-active">
                      <i class="fa fa-hourglass-half"></i>
                      En cours
                  </span> `;

              if (card.closed) {

                // Carte clôturée
                closedHtml = `
                  <span class="card-status status-closed">
                    <i class="fa fa-lock"></i>
                    Clôturée
                  </span>
                `;

                if (card.finished) {
                  // Carte clôturée
                  finishedHtml = `
                      <span class="card-status card-activate">
                          <i class="fa fa-lock"></i>
                          Terminée
                        </span>
                      `;
                }else{
                  finishedHtml =  `
                    <span class="card-status card-abandoned">
                      <i class="fa fa-exclamation-triangle"></i>
                      Abandonnée
                    </span> `;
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

              } else {

                // Carte en cours
                if (this.isSupAdmin$) {

                  closedHtml = `
                  <span class="card-status status-active">
                    <button
                      type="button"
                      class="btn btn-sm btn-outline-primary check-password-btn"
                      data-id="${card.publicId}">
                        <i class="fa fa-hourglass-half"></i>
                      En cours
                    </button>
                  </span>
                  `;

                } else {

                  closedHtml = `
                    <span class="card-status status-active">
                      <i class="fa fa-hourglass-half"></i>
                      En cours
                    </span>
                  `;
                }

                if (card.finished) {
                  // Carte clôturée
                  finishedHtml = `
                      <span class="card-status card-activate">
                          <i class="fa fa-lock"></i>
                          Terminée
                        </span>
                      `;
                }
              }

              // --------------------------------------------------
              // Apperçu
              // --------------------------------------------------
              let viewHtml = ``;

              if (this.authService.isSupAdmin()){
                viewHtml = `
                  <div class="d-flex justify-content-center gap-1">

                    <button
                      type="button"
                      class="btn btn-sm btn-outline-dark view-btn"
                      data-id="${card.publicId}"
                      title="Apperçu">
                      <i class="fa fa-rocket"></i>
                    </button>
                    <button
                      type="button"
                      class="btn btn-outline-info btn-sm history-btn"
                      data-id="${card.publicId}"
                      title="Historique">
                      <i class="fas fa-history"></i>
                    </button>
                  </div>
                `
              }else{
                viewHtml = `
                  <div class="d-flex justify-content-center gap-1">

                    <button
                      type="button"
                      class="btn btn-sm btn-outline-dark view-btn"
                      data-id="${card.publicId}"
                      title="Apperçu">
                      <i class="fa fa-rocket"></i>
                    </button>
                  </div>
                `
              }
              // --------------------------------------------------
              // Actions
              // --------------------------------------------------
              let actionsHtml = ``;
              if (this.authService.isAdmin() || this.authService.isSupAdmin()){
                actionsHtml = `
                <div class="d-flex justify-content-center gap-1">

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-info detail-btn"
                    data-id="${card.publicId}"
                    title="Voir les détails">
                    <i class="fa fa-eye"></i>
                  </button>

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-warning update-btn"
                    data-id="${card.publicId}"
                    title="Modifier">
                    <i class="fa fa-pencil"></i>
                  </button>

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-danger delete-btn"
                    data-id="${card.publicId}"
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
                    class="btn btn-sm btn-outline-info detail-btn"
                    data-id="${card.publicId}"
                    title="Voir les détails">
                    <i class="fa fa-eye"></i>
                  </button>

                </div>
              `;

              }

              // --------------------------------------------------
              // Ligne DataTable
              // --------------------------------------------------
              return [
                card.number ?? '',
                card.amount ?? '',
                card.firstDeposit ?? '',
                card.authorizedTotal ?? '',
                card.amountTotal ?? '',
                card.withdrawnTotal ?? '',
                finishedHtml,
                closedHtml,
                withdrawnHtml,
                viewHtml,
                actionsHtml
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

            // Brancher les événements sur les boutons
            this.initDataTableEventCards();

            this.showModal('cardsModal');
          },

          error: (err) => {
            console.error('Erreur lors du chargement des cartes :', err);
          }
        });
      }



      private initDataTableEventCards(): void {

        // Supprimer les anciennes cartes
        $('#cardsTable tbody').off('click', '.check-password-btn');
        $('#cardsTable tbody').off('click', '.view-btn');
        $('#cardsTable tbody').off('click', '.history-btn');
        $('#cardsTable tbody').off('click', '.detail-btn');
        $('#cardsTable tbody').off('click', '.delete-btn');
        $('#cardsTable tbody').off('click', '.update-btn');

        // CLOTURE
        $('#cardsTable tbody').on(
          'click',
          '.check-password-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const card = this.cards.find(
              c => c.publicId === publicId
            );

            if (card) {
              this.openCheckPasswordModal(card);
            }
          }
        );

        // APPERCU
        $('#cardsTable tbody').on(
          'click',
          '.view-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const card = this.cards.find(
              c => c.publicId === publicId
            );

            if (card) {
              this.openViewModal(card);
            }
          }
        );

        // APPERCU
        $('#cardsTable tbody').on(
          'click',
          '.history-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const card = this.cards.find(
              c => c.publicId === publicId
            );

            if (card) {
              this.openHistoryModal(card);
            }
          }
        );

        // DETAIL
        $('#cardsTable tbody').on(
          'click',
          '.detail-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const card = this.cards.find(
              c => c.publicId === publicId
            );

            if (card) {
              this.openDetailModal(card);
            }
          }
        );

        // DELETE
        $('#cardsTable tbody').on(
          'click',
          '.delete-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const card = this.cards.find(
              c => c.publicId === publicId
            );

            if (card) {
              this.openDeleteModal(card);
            }
          }
        );

        // DELETE
        $('#cardsTable tbody').on(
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

      finTotalAmountCustomerClosedCards(customerId: number){
        this.cardService.getTotalAmountCustomerClosedCards(customerId).subscribe({
          next: (total) => {
            this.totalAmountCustomerClosed = total;
          },
          error: (err) => console.log(err)
        })
      }

      getDeposits(card: Card){
        this.numCard = card.number!;
        this.depositService.getDepositByCard(card.publicId!).subscribe({
          next: (data) => {
            this.deposits = data;
            this.showModal('depositsModal');
          },
          error: (err) => console.log(err)
        });

      }

      getCustomers(){
        this.customerService.getCustomers().subscribe({
          next: (data) => this.customers = data,
          error: (err) => console.log(err)
        });
      }

      getUsers(){
        this.userService.getUsers().subscribe({
          next: (data) => this.users = data,
          error: (err) => console.log(err)
        });
      }

      openAddModal(){
        this.resetCardForm();
        this.errorMessage = '';
        this.showModal('addCardModal');
      }


      addCard(form: NgForm): void {

        if (!this.authService.isAdmin() && !this.authService.isCustomer()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        if (form.invalid) {
          return;
        }

        this.cardService.addCard(this.card).subscribe({
          next: () => {
            form.resetForm();
            this.resetCardForm();

            this.statusInfo = true;
            this.errorMessage = '';

            // Actualiser les données
            this.fetchCards();

            // Ouvrir la modale d'information après la fermeture
            setTimeout(() => {
              this.showModal('infoModal');
            }, 400);
          },
          error: (err) => {
            console.error(err);
            this.errorMessage = err.error;
          }
        });
      }

      openUpdateModal(publicId: string){
        this.cardService.getCard(publicId).subscribe({
          next:data => {
            this.errorMessage = '';
            this.card = { ...data };
            this.showModal('updateCardModal');
          },
          error: (err) => console.log(err)
        });
      }

      updCard(form: NgForm): void {

        if (!this.authService.isAdmin()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        if (form.invalid) {
          return;
        }

        this.cardService.updateCard(this.card).subscribe({
          next: () => {
            this.statusInfo = false;
            this.errorMessage = '';

            // Fermer la modale de modification
            this.hideModal('updateCardModal');

            // Actualiser les données
            this.fetchCards();
            this.loadCards();

            // Ouvrir la modale d'information après la fermeture
            setTimeout(() => {
              this.showModal('infoModal');
            }, 400);
          },
          error: (err) => {
            console.error(err);
            this.errorMessage = err.error;
          }
        });
      }

      /**
       * Ouvrir la modale d'ajout
       */
      openStatModal(): void {
        this.cardService.getTotalAmount().subscribe({
          next: (total) => {
            this.amountTotal = total;
          }, error: (err) => {}
        });

         this.cardService.getTotalWithdrawn().subscribe({
          next: (total) => {
            this.withdrawnTotal = total;
          }, error: (err) => {}
        });

        this.cardService.getCardTotal().subscribe({
          next: (total) => {
            this.cardTotal = total;
          }, error: (err) => {}
        });

        this.cardService.getAmountTotalCardClosed().subscribe({
          next: (total) => {
            this.amountTotalClosed = total;
          }, error: (err) => {}
        });

        this.showModal('statModal');
      }

      verifyPassword(): void {

        this.passwordError = '';
        this.passwordVerified = false;

        if (this.passwordForm.invalid) {
          this.passwordForm.markAllAsTouched();

          return;
        }

        const password = this.passwordForm.get('password')?.value;

        if (!password) {
          this.passwordError = 'Veuillez saisir votre mot de passe.';
          return;
        }

        const request: PasswordRequest = {
          password: password
        };

        this.isVerifyingPassword = true;

        this.authService.existsPassword(request).subscribe({

          next: (valid: boolean) => {

            this.isVerifyingPassword = false;

            if (valid) {

              this.passwordVerified = true;
              this.passwordError = '';

              this.hideModal('checkPasswordModal');

              setTimeout(() => {
                this.openClosedModal(this.selectedCard!);
              }, 300);
            }else {

              this.passwordVerified = false;

              this.passwordError =
                'Le mot de passe saisi est incorrect. Veuillez vérifier votre saisie et réessayer.';

              this.passwordForm.get('password')?.reset();
              this.passwordForm.get('password')?.markAsTouched();
            }
          },

          error: (error) => {

            this.isVerifyingPassword = false;
            this.passwordVerified = false;

            console.error(
              'Erreur lors de la vérification du mot de passe :',
              error
            );

            if (error.status === 404) {

              this.passwordError =
                'Impossible de vérifier le mot de passe : utilisateur introuvable.';

            } else if (error.status === 400) {

              this.passwordError =
                'Les informations fournies sont invalides.';

            } else {

              this.passwordError =
                'Une erreur est survenue lors de la vérification. Veuillez réessayer ultérieurement.';
            }
          }
        });
      }

      getTotalRecipeCards(){
        this.cardService.getRecipeByClosed().subscribe({
          next: (data) => {
            this.recipe = data;
          },
          error: (err) => console.log(err)
        })
      }

      download(cardPublicId: string) {

        this.depositService.downloadPdf(cardPublicId).subscribe(blob => {

          const url = window.URL.createObjectURL(blob);

          const a = document.createElement('a');

          a.href = url;

          a.download = 'carte.pdf';

          a.click();

          window.URL.revokeObjectURL(url);

        });

      }

      amountWithdrawnTotal(card: Card): number {
        const amount = card.amount ?? 0;
        const amountTotal = card.amountTotal ?? 0;
        const maxSpaceRemove = card.maxSpaceRemove ?? 0;

        const removeCount = card.finished
          ? maxSpaceRemove
          : Math.max(0, maxSpaceRemove + 1);

        return Math.max(0, amountTotal - (removeCount * amount));
      }

      openCheckPasswordModal(card: Card){
        this.initPassword();
        this.passwordVerified = false;
        this.selectedCard = card;
        this.showModal('checkPasswordModal');
      }

      openClosedModal(card: Card){
        this.selectedCard = card;
        this.showModal('closedModal');
      }


      private showModal(id: string) {
        $('#' + id).modal('show');
      }

      private hideModal(id: string) {
        $('#' + id).modal('hide');
      }

}
