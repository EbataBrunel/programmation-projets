
import { interval, Subscription } from 'rxjs';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { CustomerService } from 'src/app/services/customer/customer.service';
import { SettingService } from 'src/app/services/setting/setting.service';
import { CardService } from 'src/app/services/card/card.service';
import { Card } from 'src/app/core/models/Card';
import { DATATABLE_FR } from 'src/app/core/config/datatable-fr';
import { DepositService } from 'src/app/services/deposit/deposit.service';
import { TableDeposit } from 'src/app/core/models/TableDeposit';
import { RegulationService } from 'src/app/services/regulation/regulation.service';
import { Regulation } from 'src/app/core/models/Regulation';
import { PasswordRequest } from 'src/app/core/models/PasswordRequest';
import { ChatService } from 'src/app/services/chat/chat.service';
import { AgencySchedule } from 'src/app/core/models/AgencySchedule';
import { AgencyScheduleService } from 'src/app/services/agency-schedule/agency-schedule.service';
import { PassageDateRequest } from 'src/app/core/models/PassageDateRequest';
import { LoanRequestService } from 'src/app/services/loan-request/loan-request.service';

declare var $: any;

@Component({
  selector: 'app-dashboard-customer',
  templateUrl: './dashboard-customer.component.html',
  styleUrls: ['./dashboard-customer.component.css']
})
export class DashboardCustomerComponent implements OnInit, OnDestroy {

  cards: Card[] = [];
  cardsClosedNotWithdrawn: Card[] = [];
  cardsClosed: Card[] = [];
  tableDeposits: TableDeposit[] = [];
  regulations: Regulation[] = [];

  schedules: AgencySchedule[] = [];
  selectedCardIds: number[] = [];
  selectedScheduleId: number | null = null;

  loadingSchedules = false;
  saving = false;

  amountTotalWindrawn = 0;
  amountTotalToWithdarwPassage = 0;

  selectedCard: Card | null = null;

  totalAmountCustomerClosed = 0;
  customerId: number | null = 0;
  customerPublicId: string | null = null;
  closed = false;
  today: Date = new Date();

  countUnread = 0;
  countlaonRequest = 0;

  statusInfo = false;

  passwordForm!: FormGroup;

  isVerifyingPassword = false;
  passwordVerified = false;
  showPassword: boolean = false;
  passwordError = '';

  cardSelected: Card | null = null;

  error: string = '';

  private refreshSubscription?: Subscription;

  setting$ = this.settingService.setting$;
  customer$ = this.customerService.customer$;

  dataTable: any;
  showWithdrawalReminder = false;

  constructor(
    private titleService: Title,
    private customerService: CustomerService,
    private settingService: SettingService,
    private loanRequestService: LoanRequestService,
    private cardService: CardService,
    private depositService: DepositService,
    private regulationService: RegulationService,
    private chatService: ChatService,
    private scheduleService: AgencyScheduleService,
    private fb: FormBuilder
  ) {
    this.settingService.setting$.subscribe(setting => {
      if (setting?.nameApp) {
        this.titleService.setTitle(`Tableau de bord | ${setting.nameApp}`);
      }
    });
  }

  ngOnInit(): void {
    this.fetchCards();
    this.getRegulations();
    this.loadClosedNonWithdrawnCardsByCustomer();
    this.finTotalAmountCustomerClosedCards();
    this.getTotalAmountToWithdrawCustomer();
    this.countChatUnread();
    this.countLoanRequestStatus();
    this.loadSchedules();
    this.initPassword();

    // Actualiser les compteurs toutes les 5 secondes.
    this.refreshSubscription = interval(5000).subscribe(() => {
      this.refreshDashboardCounters();
    });
  }

  /**
   * Actualise les informations qui peuvent changer pendant
   * que le client reste sur son tableau de bord.
   */
  refreshDashboardCounters(): void {
    // Actualiser le nombre de messages non lus.
    this.countChatUnread();

    // Actualiser les retraits en attente sans rouvrir la modal.
    this.loadClosedNonWithdrawnCardsByCustomer(true);

    // Actualiser le nombre de requête en cours de traitement.
    this.countLoanRequestStatus();
  }

  initPassword(): void {
    this.passwordForm = this.fb.group({
      password: ['', [
        Validators.required,
        Validators.minLength(1)
      ]]
    });
  }

  getCurrentCustomer(): void {
    this.customer$.subscribe({
      next: (customer) => {
        if (!customer || !customer.publicId) {
          console.error('Aucun client connecté.');
          return;
        }

        this.customerId = customer.id!;
        this.customerPublicId = customer.publicId!;
      },
      error: (err) => console.log(err)
    });
  }

  openCardsModal(): void {
    this.fetchCards();
    this.showModal('cardsModal');
  }

  loadSchedules(): void {
    this.loadingSchedules = true;

    this.scheduleService.getSchedulesFromTomorrow().subscribe({
      next: (schedules) => {
        this.schedules = schedules;
        this.loadingSchedules = false;
      },
      error: (error) => {
        console.error('Erreur lors du chargement des horaires', error);
        this.loadingSchedules = false;
      }
    });
  }

  /**
   * Charge les cartes clôturées non encore retirées.
   * showAlert = false permet d'actualiser les données sans
   * rouvrir automatiquement la fenêtre d'alerte.
   */
  loadClosedNonWithdrawnCardsByCustomer(showAlert: boolean = true): void {
    this.customer$.subscribe({
      next: (customer) => {
        if (!customer || !customer.publicId) {
          return;
        }

        const customerId = customer.id;

        this.cardService
          .getClosedNonWithdrawnCardsByCustomer(customerId!)
          .subscribe({
            next: (data) => {
              this.cardsClosedNotWithdrawn = data;

              // Afficher l'alerte uniquement lors d'un chargement
              // normal, pas lors de l'actualisation périodique.
              if (showAlert && data.length > 0) {
                setTimeout(() => {
                  this.showModal('withdrawalAlertModal');
                }, 1000);
              }
            },
            error: (err) => {
              console.error(
                'Erreur lors du chargement des retraits :',
                err
              );
            }
          });
      },
      error: (err) => {
        console.error('Erreur récupération client :', err);
      }
    });
  }

  /**
   * Nombre de requêtes en cours.
   */
  countLoanRequestStatus(){
    this.customer$.subscribe({
      next: (customer) => {
        if (!customer || !customer.publicId) {
          return;
        }

        const customerId = customer.id;

        this.loanRequestService
          .countCustomerRequestLoanStatus(customerId!)
          .subscribe({
            next: (count) => {
              this.countlaonRequest = count;
            },
            error: (err) => {
              console.error(
                'Erreur lors du chargement des prêts :',
                err
              );
            }
          });
      },
      error: (err) => {
        console.error('Erreur récupération du nombre :', err);
      }
    });
  }

  fetchCards(): void {
    this.customer$.subscribe({
      next: (customer) => {
        if (!customer || !customer.publicId) {
          console.error('Aucun client connecté.');
          return;
        }

        const customerId = customer.id;

        this.cardService.findCardsByCustomerIdPublic(customerId!).subscribe({
          next: (data) => {
            this.cards = data;

            // Détruire l'ancienne instance DataTable si elle existe.
            if ($.fn.DataTable.isDataTable('#datatablesSimple')) {
              $('#datatablesSimple').DataTable().destroy();
            }

            const rows = this.cards.map(card => {
              let withdrawnTotalHtml = `<span></span>`;

              if (card.withdrawnTotal) {
                withdrawnTotalHtml = `
                  <span>
                    <b>${card.withdrawnTotal}</b>
                  </span>
                `;
              }

              // Statut de la carte.
              let closedHtml = `
                <span class="badge bg-info text-black">
                  En cours
                </span>
              `;

              if (card.closed) {
                closedHtml = `
                  <span class="badge bg-danger text-white">
                    Clôturée
                  </span>
                `;
              }

              const actionsHtml = `
                <div class="d-flex justify-content-center gap-1">
                  <button
                    type="button"
                    class="btn btn-sm btn-outline-primary detail-btn"
                    data-id="${card.publicId}"
                    title="Voir les détails">
                    <i class="fa fa-eye"></i>
                  </button>

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-dark view-btn"
                    data-id="${card.publicId}"
                    title="Pointage">
                    <i class="fa fa-rocket"></i>
                  </button>
                </div>
              `;

              // Ligne DataTable.
              return [
                card.number ?? '',
                card.amount ?? '',
                card.authorizedTotal ?? '',
                card.amountTotal ?? '',
                withdrawnTotalHtml,
                closedHtml,
                actionsHtml
              ];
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

            // Brancher les événements sur les boutons.
            this.initDataTableEvents();
          },
          error: err => {
            this.error = err.message;
          }
        });
      },
      error: err => {
        console.error('Erreur récupération client :', err);
      }
    });
  }

  private initDataTableEvents(): void {
    // Supprimer les anciens événements pour éviter les doublons.
    $('#datatablesSimple tbody').off('click', '.detail-btn');
    $('#datatablesSimple tbody').off('click', '.view-btn');

    // Bouton DÉTAIL.
    $('#datatablesSimple tbody').on(
      'click',
      '.detail-btn',
      (event: any) => {
        const publicId = $(event.currentTarget).attr('data-id');

        if (!publicId) {
          return;
        }

        const card = this.cards.find(c => c.publicId === publicId);

        if (card) {
          this.openDetailModal(card);
        }
      }
    );

    // Bouton POINTAGE.
    $('#datatablesSimple tbody').on(
      'click',
      '.view-btn',
      (event: any) => {
        const publicId = $(event.currentTarget).attr('data-id');

        if (!publicId) {
          return;
        }

        const card = this.cards.find(c => c.publicId === publicId);

        if (card) {
          this.openTableModal(card);
        }
      }
    );
  }

  openDetailModal(card: Card): void {
    this.selectedCard = card;
    this.showModal('detailModal');
  }

  openTableModal(card: Card): void {
    this.selectedCard = card;

    this.depositService.getTableDeposit(card).subscribe({
      next: (data) => {
        this.tableDeposits = data;
        this.showModal('viewModal');
      },
      error: (err) => {
        console.error('Erreur lors du chargement des dépôts :', err);
      }
    });
  }

  getRegulations(): void {
    this.regulationService.getRegulationsPublic().subscribe({
      next: (data) => {
        this.regulations = data;
      },
      error: (err) => {
        console.error('Erreur lors du chargement des règlements :', err);
      }
    });
  }

  openRegulationModal(): void {
    this.getRegulations();
    this.showModal('regulationModal');
  }

  openCardClosedModal(closed: boolean): void {
    this.closed = closed;
    this.getCurrentCustomer();
    this.loadCustomerCardsByStatus(this.customerId!, this.closed);
  }

  loadCustomerCardsByStatus(customerId: number, closed: boolean): void {
    this.cardService.getCustomerCardsByStatus(customerId, closed).subscribe({
      next: (data) => {
        this.cardsClosed = data;
        this.showModal('cardCloseModal');
      },
      error: (err) => console.log(err)
    });
  }

  finTotalAmountCustomerClosedCards(): void {
    this.customer$.subscribe({
      next: (customer) => {
        if (!customer || !customer.publicId) {
          console.error('Aucun client connecté.');
          return;
        }

        const customerId = customer.id;

        this.cardService
          .getTotalAmountCustomerClosedCards(customerId!)
          .subscribe({
            next: (total) => {
              this.totalAmountCustomerClosed = total;
            },
            error: (err) => console.log(err)
          });
      },
      error: (err) => console.log(err)
    });
  }

  download(cardPublicId: string): void {
    this.depositService.downloadPdf(cardPublicId).subscribe(blob => {
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');

      a.href = url;
      a.download = 'carte.pdf';
      a.click();

      window.URL.revokeObjectURL(url);
    });
  }

  verifyPassword(): void {
    this.customer$.subscribe({
      next: (customer) => {
        if (!customer || !customer.publicId) {
          console.error('Aucun client connecté.');
          return;
        }

        const customerPublicId = customer.publicId;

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

        this.customerService
          .existsPassword(request, customerPublicId)
          .subscribe({
            next: (valid: boolean) => {
              this.isVerifyingPassword = false;

              if (valid) {
                if (!this.selectedCard?.publicId) {
                  this.passwordError = 'Aucune carte sélectionnée.';
                  return;
                }

                this.cardService
                  .updateWithdrawnCard(this.selectedCard.publicId)
                  .subscribe({
                    next: () => {
                      this.passwordVerified = true;
                      this.passwordError = '';
                      this.statusInfo = true;

                      // Actualiser les retraits et le montant disponible.
                      // Ne pas rouvrir la fenêtre d'alerte ici.
                      this.loadClosedNonWithdrawnCardsByCustomer(false);
                      this.getTotalAmountToWithdrawCustomer();

                      this.hideModal('validateModal');
                      this.hideModal('checkPasswordModal');
                      this.showModal('infoModal');
                    },
                    error: (err) => console.log(err)
                  });
              } else {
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
      },
      error: (err) => console.log(err)
    });
  }

  amountWithdrawnTotal(card: Card): number {
    const amount = card.amount ?? 0;
    const amountTotal = card.amountTotal ?? 0;
    const maxSpaceRemove = card.maxSpaceRemove ?? 0;

    if (card.finished) {
      return Math.max(0, amountTotal - (maxSpaceRemove * amount));
    } else {
      return Math.max(0, amountTotal - ((maxSpaceRemove + 1) * amount));
    }
  }

  countChatUnread(): void {
    this.customer$.subscribe({
      next: (customer) => {
        if (!customer || !customer.publicId) {
          return;
        }

        const customerId = customer.id;

        this.chatService.countUnreadCustomer(customerId!).subscribe({
          next: (count) => {
            this.countUnread = count;
          },
          error: (err) => console.log(err)
        });
      },
      error: (err) => console.log(err)
    });
  }

  openValidateCardModal(): void {
    this.showModal('validateModal');
  }

  openCheckPasswordModal(card: Card): void {
    this.passwordError = '';
    this.initPassword();
    this.selectedCard = card;
    this.showModal('checkPasswordModal');
  }

  // Récupérer le total à retirer pour le client.
  getTotalAmountToWithdrawCustomer(): void {
    this.customer$.subscribe({
      next: (customer) => {
        if (!customer || !customer.publicId) {
          return;
        }

        const customerId = customer.id;

        this.cardService
          .getTotalAmountToWithdrawCustomer(customerId!)
          .subscribe({
            next: (total) => {
              this.amountTotalToWithdarwPassage = total;
            },
            error: (err) => console.log(err)
          });
      },
      error: (err) => console.log(err)
    });
  }

  // Sélectionner ou désélectionner une carte.
  toggleCard(card: Card): void {
    const index = this.selectedCardIds.indexOf(card.id!);

    if (index === -1) {
      this.selectedCardIds.push(card.id!);
      this.amountTotalWindrawn += this.calculateAmountCardWithdrawn(card);
    } else {
      this.selectedCardIds.splice(index, 1);
      this.amountTotalWindrawn -= this.calculateAmountCardWithdrawn(card);
    }
  }

  // Vérifier si une carte est sélectionnée.
  isCardSelected(card: Card): boolean {
    return this.selectedCardIds.includes(card.id!);
  }

  confirmPassageDate(): void {
    this.customer$.subscribe({
      next: (customer) => {
        if (!customer || !customer.publicId) {
          console.error('Aucun client connecté.');
          return;
        }

        const customerId = customer.id;

        if (this.selectedCardIds.length === 0) {
          alert('Veuillez sélectionner au moins une carte.');
          return;
        }

        if (this.selectedScheduleId === null) {
          alert('Veuillez sélectionner un horaire.');
          return;
        }

        const request: PassageDateRequest = {
          cardIds: this.selectedCardIds,
          scheduleId: this.selectedScheduleId
        };

        this.saving = true;

        this.cardService.updatePassageDate(request).subscribe({
          next: (cards) => {
            console.log('Cartes mises à jour', cards);

            this.saving = false;
            this.statusInfo = true;

            // Mettre à jour les cartes affichées.
            cards.forEach(updatedCard => {
              const card = this.cards.find(c => c.id === updatedCard.id);

              if (card) {
                card.passageDate = updatedCard.passageDate;
              }
            });

            this.selectedCardIds = [];
            this.selectedScheduleId = null;

            this.getTotalAmountToWithdrawCustomer();
            this.loadCustomerCardsByStatus(customerId!, false);

            this.showModal('infoModal');
          },
          error: (error) => {
            console.error(
              'Erreur lors de la mise à jour de la date de passage',
              error
            );

            this.saving = false;
            alert('Une erreur est survenue.');
          }
        });
      },
      error: (err) => console.log(err)
    });
  }

  calculateAmountCardWithdrawn(card: Card): number {
    const amount = card.amount ?? 0;
    const amountTotal = card.amountTotal ?? 0;
    const maxSpaceRemove = card.maxSpaceRemove ?? 0;

    if (card.closed) {
      if (card.finished){
        return amountTotal - (amount * maxSpaceRemove);
      }else{
        return amountTotal - (amount * (maxSpaceRemove + 1));
      }
    }else{
      if(card.finished){
        return amountTotal - (amount * maxSpaceRemove);
      }else{
        return amountTotal - (amount * (maxSpaceRemove + 1));
      }
    }

  }

  updateClosedCard(publicId: string): void {
    this.cardService.updateClosedCardCustomer(publicId).subscribe({
      next: () => {
        this.statusInfo = false;

        // Actualiser les retraits et le montant sans rouvrir l'alerte.
        this.loadClosedNonWithdrawnCardsByCustomer(false);
        this.getTotalAmountToWithdrawCustomer();

        this.hideModal('validateModal');
        this.showModal('infoModal');
      },
      error: err => {
        this.error = err.message;
      }
    });
  }

  private hideModal(id: string): void {
    $('#' + id).modal('hide');
  }

  public showModal(id: string): void {
    $('#' + id).modal('show');
  }

  ngOnDestroy(): void {
    this.refreshSubscription?.unsubscribe();
  }
}
