import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Title } from '@angular/platform-browser';
import { switchMap } from 'rxjs';
import { Card } from 'src/app/core/models/Card';
import { Customer } from 'src/app/core/models/Customer';
import { CustomerCount } from 'src/app/core/models/CustomerCount';
import { CustomerDepositsCount } from 'src/app/core/models/CustomerDepositsCount';
import { Deposit } from 'src/app/core/models/Deposit';
import { DepositsByCardCount } from 'src/app/core/models/DepositsByCardCount';
import { User } from 'src/app/core/models/User';
import { AuthService } from 'src/app/services/authentication/auth.service';
import { CardService } from 'src/app/services/card/card.service';
import { DepositService } from 'src/app/services/deposit/deposit.service';
import { SettingService } from 'src/app/services/setting/setting.service';

import { DATATABLE_FR } from 'src/app/core/config/datatable-fr';
import { TitleCasePipe } from '@angular/common';
import { DepositHistory } from 'src/app/core/models/DepositHistory';

declare var $: any;

@Component({
  selector: 'app-deposit',
  templateUrl: './deposit.component.html',
  styleUrls: ['./deposit.component.css']
})
export class DepositComponent {

  customersCount: CustomerDepositsCount[] = [];
  deposits: Deposit[] = [];
  countCardsByCustomer: CustomerCount[] = []
  cards: Card[] = [];
  customers: Customer[] = [];
  depositsCard: DepositsByCardCount[] = [];
  users: User[] = []
  depositHistory: DepositHistory[] = [];
  historyDepositPublicId: string | null = null;
  historyCurrentAmount: number | string | null = null;
  historyLoading = false;
  historyError: string | null = null;

  selectedDeposit: Deposit|null = null;

  customerId: number | null = null;
  customerName!: string;
  cardNum!: string;
  error: string = '';
  errorMessage = '';

  publicId: any;
  closed!: boolean;
  amount!: number;
  amountTotal!: number;

  currentCardPublicId!: string;
  currentCardNum!: string;
  curentCustomerPublicId!: string;
  curentCustomerName!: string;

  dataTable: any;
  titleCasePipe = new TitleCasePipe();

  depositForm!: FormGroup;
  statusInfo = true;
  submitted = false;

  setting$ = this.settingService.setting$;
  isAdmin$ = this.authService.isAdmin$;
  isSupAdmin$ = this.authService.isSupAdmin$;

  constructor(
          private fb: FormBuilder,
          private titleService: Title,
          private depositService: DepositService,
          private cardService: CardService,
          private settingService: SettingService,
          private authService: AuthService
  ) {
    this.settingService.setting$.subscribe(setting => {
      if (setting?.nameApp) {
          this.titleService.setTitle(`Depôts | ${setting.nameApp}`);
      }
    });
  }

  ngOnInit(): void {
    this.initForm();
    this.fetchCustomers();
    this.getCustomers();
  }

  initForm() {
      this.depositForm = this.fb.group({
        amount: ['', Validators.required],
        cardId: [null, Validators.required]

    });
  }



  getCustomers(){
    this.cardService.getCountCardsByCustomer().subscribe({
        next: (data) => this.countCardsByCustomer = data,
        error: (err) => console.log(err)
    });
  }



  fetchCustomers(): void {


    this.depositService.getCountCardByCustomerWithDeposit().subscribe({
      next: (data) => {
        this.customersCount = data;

        // Détruire l'ancienne instance
        if ($.fn.DataTable.isDataTable('#datatablesSimple')) {
          $('#datatablesSimple').DataTable().destroy();
        }

        const rows = this.customersCount.map(customer => [
            `${customer.lastName ?? ''} ${customer.firstName ?? ''}`.trim(),
              customer.totalCards ?? '',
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
            this.openCardsModal(customerCount?.publicId, customerCount?.lastName, customerCount?.firstName);
        }
      }
    );
  }

  onCustomerChange(event: globalThis.Event) {

    const value = (event.target as HTMLSelectElement).value;

    // Réinitialiser le select des événements
    this.depositForm.get('cardId')?.reset();

    if (value !== null) {

      this.customerId = Number(value);

      this.cardService.getCustomerCardsByStatus(this.customerId, false)
        .subscribe({

          next: (data) => {
            this.cards = data;
          },
          error: (err) => console.log(err)
        });

    } else {
      this.customerId = null;
      this.cards = [];
      this.submitted = false;
    }
  }

  openCardsModal(customerPublicId: string, customerLastName: string, customerFirstName: string){

    this.curentCustomerPublicId = customerPublicId;
    this.curentCustomerName = `${customerLastName} ${customerFirstName}`;

    this.loadCards();
  }

  loadCards(){
    this.customerName = this.curentCustomerName;

    this.depositService.getCountDepositsByCardAndCustomer(this.curentCustomerPublicId).subscribe({
      next: (data) => {
        this.depositsCard = data;

        // Détruire l'ancienne instance
        if ($.fn.DataTable.isDataTable('#cardsTable')) {
          $('#cardsTable').DataTable().destroy();
        }

        const rows = this.depositsCard.map(card => {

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
                      Terminée
                    </span>
                  `;
            }else{
              finishedHtml =  `
                <span class="card-status card-abandoned">
                  Abondonnée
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
                  En attente
                </span> `;
            }
          }

          const actionHtml =  `
              <div class="d-flex justify-content-center gap-1">

                <button
                  type="button"
                  class="btn btn-sm btn-outline-info detail-btn"
                  data-id="${card.publicId}"
                  title="Voir les détails">
                  <i class="fa fa-eye"></i> ${card.totalDeposit}
                </button>
              </div>
            `;

            if (card.finished) {
                  // Carte clôturée
                  finishedHtml = `
                      <span class="card-status card-activate">
                          <i class="fa fa-lock"></i>
                          Terminée
                        </span>
                      `;
                }
          return [
            card.number ?? '',
            card.amount ?? '',
            card.authorizedTotal ?? '',
            card.amountTotal ?? '',
            withdrawnHtml,
            finishedHtml,
            closedHtml,
            actionHtml
          ]
        });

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
          'DataTable actualisé avec',
          this.customers.length,
          'cartes'
        );

        // Brancher les événements sur les boutons
        this.initDataTableCardEvents();
        this.showModal('cardsModal');
        },
        error: (err) => console.log(err)
    });
  }

  private initDataTableCardEvents(): void {

    // Supprimer les anciennes cartes
    $('#cardsTable tbody').off('click', '.detail-btn');

    // DETAIL
    $('#cardsTable tbody').on(
        'click',
        '.detail-btn',
        (event: any) => {

        const publicId = $(event.currentTarget).attr('data-id');

        if (!publicId) {
          return;
        }

        const cardCount = this.depositsCard.find(
              c => c.publicId === publicId
        );

        if (cardCount) {
           this.openDepositModal(
            cardCount.publicId,
            cardCount.number,
            cardCount.closed,
            cardCount.amount,
            cardCount.amountTotal);
        }
      }
    );
  }

  openDepositModal(cardPublicId: string, cardNum: string, isClosed: boolean, amount: number, amountTotal: number){
    this.currentCardPublicId = cardPublicId;
          this.currentCardNum= cardNum;
          this.closed = isClosed;
          this.amount = amount;
          this.amountTotal = amountTotal;

    this.loadDeposits();
  }

  loadDeposits() {
    this.cardNum = this.currentCardNum;

    this.depositService.getDepositByCard(this.currentCardPublicId).subscribe({
        next: data => {

          this.deposits = data;

          const rows = this.deposits.map(deposit => {

            let actionHtml = ``;

            if (this.authService.isSupAdmin()){
              if (this.closed){
                actionHtml = `
                <div class="d-flex justify-content-center gap-1">

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-warning update-btn"
                    data-id="${deposit.publicId}"
                    title="Modifier"
                    disabled>
                    <i class="fa fa-pencil"></i>
                  </button>

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-danger delete-btn"
                    data-id="${deposit.publicId}"
                    title="Supprimer"
                    disabled>
                    <i class="fa fa-trash"></i>
                  </button>

                  <button
                    type="button"
                    class="btn btn-outline-primary btn-sm history-btn"
                    data-id="${deposit.publicId}"
                    title="Historique">
                    <i class="fa fa-history"></i>
                  </button>

                </div>
              `;
              }else{
                actionHtml = `
                <div class="d-flex justify-content-center gap-1">

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-warning update-btn"
                    data-id="${deposit.publicId}"
                    title="Modifier">
                    <i class="fa fa-pencil"></i>
                  </button>

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-danger delete-btn"
                    data-id="${deposit.publicId}"
                    title="Supprimer">
                    <i class="fa fa-trash"></i>
                  </button>

                  <button
                    type="button"
                    class="btn btn-outline-primary btn-sm history-btn"
                    data-id="${deposit.publicId}"
                    title="Historique">
                    <i class="fa fa-history"></i>
                  </button>

                </div>
              `;
              }
            }else{
              if (this.closed){
                actionHtml = `
                <div class="d-flex justify-content-center gap-1">

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-warning update-btn"
                    data-id="${deposit.publicId}"
                    title="Modifier"
                    disabled>
                    <i class="fa fa-pencil"></i>
                  </button>

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-danger delete-btn"
                    data-id="${deposit.publicId}"
                    title="Supprimer"
                    disabled>
                    <i class="fa fa-trash"></i>
                  </button>

                </div>
              `;
              }else{
                if (this.authService.isAdmin()){
                  actionHtml = `
                    <div class="d-flex justify-content-center gap-1">

                      <button
                        type="button"
                        class="btn btn-sm btn-outline-warning update-btn"
                        data-id="${deposit.publicId}"
                        title="Modifier">
                        <i class="fa fa-pencil"></i>
                      </button>

                      <button
                        type="button"
                        class="btn btn-sm btn-outline-danger delete-btn"
                        data-id="${deposit.publicId}"
                        title="Supprimer">
                        <i class="fa fa-trash"></i>
                      </button>

                    </div>
                  `;
                }else{
                  actionHtml = `
                    <div class="d-flex justify-content-center gap-1">

                      <button
                        type="button"
                        class="btn btn-sm btn-outline-warning update-btn"
                        data-id="${deposit.publicId}"
                        title="Modifier"
                        disabled>
                        <i class="fa fa-pencil"></i>
                      </button>

                      <button
                        type="button"
                        class="btn btn-sm btn-outline-danger delete-btn"
                        data-id="${deposit.publicId}"
                        title="Supprimer"
                        disabled>
                        <i class="fa fa-trash"></i>
                      </button>

                    </div>
                  `;
                }

              }

            }

            return [
              deposit.amount ?? '',

              deposit.createdAt
                ? new Date(deposit.createdAt).toLocaleDateString('fr-FR', {
                    day: '2-digit',
                    month: '2-digit',
                    year: 'numeric'
                  })
                : '',

              `${deposit.userLastName?.toUpperCase() ?? ''} ${
                this.titleCasePipe.transform(deposit.userFirstName ?? '')
              }`.trim(),

              actionHtml
            ];
          });

          //const showActions = isAdmin === true && this.closed === false;

          this.dataTable = $('#depositsTable').DataTable({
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
              },
              /*{
                targets: 3,
                visible: showActions
              }*/
            ]
          });

          this.initDataTableDepositEvents();
          this.showModal('depositsModal');
        },

        error: err => console.log(err)
    });

  }

  private initDataTableDepositEvents(): void {

        // Supprimer les anciennes cartes
        $('#depositsTable tbody').off('click', '.history-btn');
        $('#depositsTable tbody').off('click', '.delete-btn');
        $('#depositsTable tbody').off('click', '.update-btn');

        // HISTORY
        $('#depositsTable tbody').on(
          'click',
          '.history-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const depsoit = this.deposits.find(
              c => c.publicId === publicId
            );

            if (depsoit) {
              this.openHistoryModal(depsoit);
            }
          }
        );

        // DELETE
        $('#depositsTable tbody').on(
          'click',
          '.delete-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const depsoit = this.deposits.find(
              c => c.publicId === publicId
            );

            if (depsoit) {
              this.openDeleteModal(depsoit);
            }
          }
        );

        // DELETE
        $('#depositsTable tbody').on(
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

  openDeleteModal(deposit: Deposit) {
    this.selectedDeposit = deposit;
    this.showModal('deleteModal');
  }

  deleteContribution(publicId:any){

    if (!this.authService.isSupAdmin()) {
        this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
        return;
    }

    this.depositService.deleteDeposit(publicId).subscribe({
      next: () => {
        this.hideModal('deleteModal');

        // Mise à jour du tableau principal
        this.fetchCustomers();

        // Recharger les évènements
        this.loadCards();

        // Recharge uniquement les contributions
        this.loadDeposits();
      },
      error: (err) => console.log(err)
    });
  }


  openHistoryModal(deposit: Deposit) {
    this.selectedDeposit = deposit;
    this.depositService.getHistory(deposit.publicId!).subscribe({
      next: (data) => {
        this.depositHistory = data;
        this.showModal('depositHistoryModal');
      },
      error: err => this.error = err.message
    });

  }

   openAllHistoryModal() {
    this.depositService.getAllHistory().subscribe({
      next: (data) => {
        this.selectedDeposit = null;
        this.depositHistory = data;
        this.showModal('depositHistoryModal');
      },
      error: err => this.error = err.message
    });

  }

  openAddModal(){
    this.errorMessage = '';
    this.customerId = null;
    this.submitted = false;
    this.initForm();
    this.showModal('addDepositModal');
  }

  addDeposit(){

    if (!this.authService.isAdmin() && !this.authService.isCustomer()) {
      this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
      return;
    }

    this.submitted = true;
    this.errorMessage = '';

    if (this.customerId === null) {
      return;
    }

    const formData = new FormData();

    formData.append(
      'data',
      new Blob([JSON.stringify(this.depositForm.value)], { type: 'application/json' })
    );

    this.depositService.addDeposit(formData).subscribe({
      next: () => {
        // Réinitialisation complète du formulaire
        this.initForm();
        this.statusInfo = true;
        this.fetchCustomers();
        this.hideModal('addDepositModal');
        this.showModal('infoModal');
      },
      error: (err) => {

        console.log(err);

        this.errorMessage = err.error;

      }
    });
  }

  openUpdateModal(publicId: string) {

    this.errorMessage = '';

    this.depositService.getDeposit(publicId)
      .pipe(
        switchMap(deposit => {

          this.publicId = deposit.publicId;

          this.depositForm.patchValue({
                  amount: deposit.amount,
                  cardId: deposit.cardId
          });

          return this.cardService.getCardById(deposit.cardId!);
        }),

          switchMap(card => {

            this.customerId = card.customerId;

                return this.cardService.getCustomerCardsByStatus(card.customerId, false);
          })
        )
        .subscribe({
              next: cards => {
                this.cards = cards
                this.showModal('updateDepositModal');
              },
              error: err => {
                console.log(err);
              }
        });
  }


  updDeposit() {

    if (!this.authService.isAdmin()) {
      this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
      return;
    }

    this.errorMessage = '';
    this.submitted = true;

    const formData = new FormData();

    formData.append(
      'data',
      new Blob([JSON.stringify(this.depositForm.value)], { type: 'application/json' })
    );

    this.depositService.updateDeposit(this.publicId, formData).subscribe({
      next:() => {
              this.statusInfo = false;
              this.fetchCustomers();
              this.loadCards();
              this.loadDeposits();
              this.hideModal('updateDepositModal');
              this.showModal('infoModal');
      },
      error: (err) => {

          console.log(err);

          this.errorMessage = err.error;

      }
    });
  }

  private showModal(id: string) {
    $('#' + id).modal('show');
  }

  private hideModal(id: string) {
    $('#' + id).modal('hide');
  }

}
