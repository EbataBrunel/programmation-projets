import { interval, Subscription } from 'rxjs';
import { Component, OnDestroy } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { Router } from '@angular/router';
import { LoanRequestStatus } from 'src/app/core/enum/LoanRequestStatus';
import { SalaryPaymentStatus } from 'src/app/core/enum/SalaryPaymentStatus';
import { Card } from 'src/app/core/models/Card';
import { Customer } from 'src/app/core/models/Customer';
import { CustomerWithdrawal } from 'src/app/core/models/CustomerWithdrawal';
import { DailyWithdrawal } from 'src/app/core/models/DailyWithdrawal';
import { Deposit } from 'src/app/core/models/Deposit';
import { Regulation } from 'src/app/core/models/Regulation';
import { SalaryPayment } from 'src/app/core/models/SalaryPayment';
import { User } from 'src/app/core/models/User';
import { AuthService } from 'src/app/services/authentication/auth.service';
import { CardService } from 'src/app/services/card/card.service';
import { ChatService } from 'src/app/services/chat/chat.service';
import { ContactService } from 'src/app/services/contact/contact.service';
import { CustomerService } from 'src/app/services/customer/customer.service';
import { DepositService } from 'src/app/services/deposit/deposit.service';
import { LoanRequestService } from 'src/app/services/loan-request/loan-request.service';
import { MessageService } from 'src/app/services/message/message.service';
import { RegulationService } from 'src/app/services/regulation/regulation.service';
import { SalaryPaymentService } from 'src/app/services/salary-payment/salary-payment.service';
import { SettingService } from 'src/app/services/setting/setting.service';
import { UserService } from 'src/app/services/user/user.service';

declare var $: any;

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnDestroy{
  users: User[] = [];
  customers: Customer[] = [];
  cards: Card[] = [];
  deposits: Deposit[] = [];
  regulations: Regulation[] = [];
  dailyWithdrawals: DailyWithdrawal[] = [];
  customerWithdrawals: CustomerWithdrawal[] = [];
  paymensPending: SalaryPayment[] = [];

  salaryPaymentStatus = SalaryPaymentStatus;
  loanRequestStatus = LoanRequestStatus;
  showWithdrawalReminder = false;
  loadingDailyWithdrawals = false;
  datePassage: string = '';

  currentUserId = 0;
  countMessageUnread = 0;
  totalContactStatus = 0;
  countChatUnread = 0;
  countPaymentPending = 0;
  countLoanPending = 0;
  countLoanProcess = 0;

  error: string = '';

  private refreshSubscription?: Subscription;

  isAdmin$ = this.authService.isAdmin$;
  isSupAdmin$ = this.authService.isSupAdmin$;
  setting$ = this.settingService.setting$;

  public constructor(
    private titleService: Title,
    private router: Router,
    private settingService: SettingService,
    private userService: UserService,
    private customerService: CustomerService,
    private cardService: CardService,
    private depositService: DepositService,
    private regulationService: RegulationService,
    private contactService: ContactService,
    private messageService: MessageService,
    private chatService: ChatService,
    private authService: AuthService,
    private paymentService: SalaryPaymentService,
    private loanRequestService: LoanRequestService
  ){
    this.settingService.setting$.subscribe(setting => {
      if (setting?.nameApp) {
        this.titleService.setTitle(`Tableau de bord | ${setting.nameApp}`);
      }
    });
  }

  ngOnInit(){

      this.fetchdashboard();
      this.loadDailyWithdrawals();
      this.getPaymentsPending();

      // Actualiser les compteurs toutes les 5 secondes
      this.refreshSubscription = interval(5000).subscribe(() => {
        this.refreshDashboardCounters();
      });
  }


  refreshDashboardCounters(): void {

    this.customerService.getCustomers().subscribe({
        next: (data) => {
          this.customers = data;
        },
        error: (err) => console.error('Erreur customers :', err)
      });

      this.userService.getUsers().subscribe({
        next: (data) => {
          this.users = data;
        },
        error: (err) => console.error('Erreur users :', err)
      });

      this.cardService.getCards().subscribe({
        next: (data) => {
          this.cards = data;
        },
        error: (err) => console.error('Erreur cards :', err)
      });

      this.depositService.getDeposits().subscribe({
        next: (data) => {
          this.deposits = data;
        },
        error: (err) => console.error('Erreur deposits :', err)
      });


    // Contacts non lus
    this.contactService.getCountContactStatus(0).subscribe({
      next: (count) => {
        this.totalContactStatus = count;
      },
      error: (err) => console.error('Erreur contacts :', err)
    });

    // Messages non lus
    this.messageService.countUnread().subscribe({
      next: (count) => {
        this.countMessageUnread = count;
      },
      error: (err) => console.error('Erreur messages :', err)
    });

    // Rémunérations en attente
    this.paymentService
      .getPaymentsByStatus(this.salaryPaymentStatus.PENDING)
      .subscribe({
        next: (data) => {
          this.countPaymentPending = data.length;
          this.paymensPending = data;
        },
        error: (err) => console.error('Erreur rémunérations :', err)
      });

    // Demandes de prêt en attente
    this.loanRequestService
      .getByStatus(this.loanRequestStatus.EN_ATTENTE)
      .subscribe({
        next: (data) => {
          this.countLoanPending = data.length;
        },
        error: (err) => console.error('Erreur prêts en attente :', err)
      });

    // Demandes de prêt en cours d'étude
    this.loanRequestService
      .getByStatus(this.loanRequestStatus.EN_ETUDE)
      .subscribe({
        next: (data) => {
          this.countLoanProcess = data.length;
        },
        error: (err) => console.error('Erreur prêts en étude :', err)
      });


    /*
      * Nombre de chats non lus
      */
      this.chatService.countUnread().subscribe({
        next: (count)  => {
          this.countChatUnread = count;
        },
        error: (err) => console.error('Erreur de chats :', err)
      })
  }


  fetchdashboard(): void {

      this.customerService.getCustomers().subscribe({
        next: (data) => {
          this.customers = data;
        },
        error: err => this.error = err.message
      });

      this.userService.getUsers().subscribe({
        next: (data) => {
          this.users = data;
        },
        error: err => this.error = err.message
      });

      this.cardService.getCards().subscribe({
        next: (data) => {
          this.cards = data;
        },
        error: err => this.error = err.message
      });

      this.depositService.getDeposits().subscribe({
        next: (data) => {
          this.deposits = data;
        },
        error: err => this.error = err.message
      });

      this.regulationService.getRegulations().subscribe({
        next: (data) => {
          this.regulations = data;
        },
        error: err => this.error = err.message
      });

      /*
      * Nombre de contacts non lus
      */
      this.contactService.getCountContactStatus(0).subscribe({
        next: (data) => {
          this.totalContactStatus = data;
        },
        error: err => this.error = err.message
      });

      /*
      * Nombre de messages non lus
      */
      this.messageService.countUnread().subscribe({
        next: (count)  => {
          this.countMessageUnread = count;
        },
        error: err => this.error = err.message
      })

      /*
      * Nombre de chats non lus
      */
      this.chatService.countUnread().subscribe({
        next: (count)  => {
          this.countChatUnread = count;
        },
        error: err => this.error = err.message
      })

      /*
      * Nombre de paiement en attente
      */

      this.paymentService.getPaymentsByStatus(this.salaryPaymentStatus.PENDING).subscribe({
        next: (data) => {
          this.countPaymentPending = data.length;
          // Ouvrir la modal après réception des données
            if (this.countPaymentPending > 0) {

              setTimeout(() => {
                this.showModal('withdrawalAlertModal');
              }, 500);

            }
        },
        error: err => this.error = err.message
      })

      /*
      * Nombre de requête de prêt en attente et en étude
      */
      this.loanRequestService.getByStatus(this.loanRequestStatus.EN_ATTENTE).subscribe({
        next: (data) => {
          this.countLoanPending = data.length;
        },
        error: err => this.error = err.message
      });

      this.loanRequestService.getByStatus(this.loanRequestStatus.EN_ETUDE).subscribe({
        next: (data) => {
          this.countLoanProcess = data.length;
        },
        error: err => this.error = err.message
      })

  }

  loadDailyWithdrawals(): void {
    this.loadingDailyWithdrawals = true;

    this.cardService.getDailyWithdrawals().subscribe({
      next: (data) => {
        this.dailyWithdrawals = data;
        this.loadingDailyWithdrawals = false;
      },
      error: (error) => {
        console.error(
          'Erreur lors du chargement des retraits par jour :',
          error
        );

        this.dailyWithdrawals = [];
        this.loadingDailyWithdrawals = false;
      }
    });
  }

  openPassageDateModal(date: string){
    this.datePassage = date;
    this.loadWithdrawalsByDate(date);
    this.showModal('datePassageModal')
  }

  loadWithdrawalsByDate(date: string): void {

    this.cardService.getWithdrawalsByDate(date).subscribe({
      next: (data) => {
        this.customerWithdrawals = data;
      },
      error: (error) => {
        console.error(
          'Erreur lors du chargement des retraits',
          error
        );
      }
    });
  }

  // Format de la date
  getWithdrawalDateLabel(date: string): string {
    const withdrawalDate = new Date(date);

    const today = new Date();
    today.setHours(0, 0, 0, 0);

    const yesterday = new Date(today);
    yesterday.setDate(today.getDate() - 1);

    withdrawalDate.setHours(0, 0, 0, 0);

    if (withdrawalDate.getTime() === today.getTime()) {
      return "Aujourd'hui";
    }

    if (withdrawalDate.getTime() === yesterday.getTime()) {
      return "Hier";
    }

    return this.formatDate(withdrawalDate);
  }

  getPaymentsPending(){
    this.paymentService.getPaymentsByStatus(this.salaryPaymentStatus.PENDING).subscribe({
        next: (data) => {
          this.paymensPending = data;
        },
        error: err => this.error = err.message
      })
  }

  private formatDate(date: Date): string {
    const day = String(date.getDate()).padStart(2, '0');
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const year = date.getFullYear();

    return `${day}/${month}/${year}`;
  }

  openValidatePaymentModal(){
    this.getPaymentsPending();
    this.showModal('paymentsModal');
  }

  paymentsAccess(){
    this.hideModal('paymentsModal');
    this.hideModal('withdrawalAlertModal');
    this.router.navigate(['/payments']);
  }

  public showModal(id: string) {
    $('#' + id).modal('show');
  }

  public hideModal(id: string) {
    $('#' + id).modal('hide');
  }

  ngOnDestroy(): void {
    this.refreshSubscription?.unsubscribe();
  }

}
