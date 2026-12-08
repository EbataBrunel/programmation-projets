import { Component } from '@angular/core';
import { FormBuilder, FormGroup, NgForm, Validators } from '@angular/forms';
import { Title } from '@angular/platform-browser';
import { PasswordRequest } from 'src/app/core/models/PasswordRequest';
import { SalaryPayment } from 'src/app/core/models/SalaryPayment';
import { AuthService } from 'src/app/services/authentication/auth.service';
import { SalaryPaymentService } from 'src/app/services/salary-payment/salary-payment.service';
import { SettingService } from 'src/app/services/setting/setting.service';
import { UserService } from 'src/app/services/user/user.service';

import { DATATABLE_FR } from 'src/app/core/config/datatable-fr';
import { UserPaymentCount } from 'src/app/core/models/UserPaymentCount';
import { User } from 'src/app/core/models/User';
import { PaymentCountByYear } from 'src/app/core/models/PaymentCountByYear';
import { SalaryPaymentMethod } from 'src/app/core/enum/SalaryPaymentMethod';
import { SalaryPaymentStatus } from 'src/app/core/enum/SalaryPaymentStatus';
import { ContractService } from 'src/app/services/contract/contract.service';
import { Contract } from 'src/app/core/models/Contract';
import { catchError, forkJoin, map, Observable, of } from 'rxjs';

declare var $: any;

@Component({
  selector: 'app-salary-payment',
  templateUrl: './salary-payment.component.html',
  styleUrls: ['./salary-payment.component.css']
})
export class SalaryPaymentComponent {
      payments: SalaryPayment[] = [];
      paymentsStat: SalaryPayment[] = [];
      usersCount: UserPaymentCount[] = [];
      users: User[] = [];
      paymentsByYearCount: PaymentCountByYear[] = [];

      usersNotPaid: User[] = [];

      contracts: Contract[] = [];

      yearMonths: string[] = [];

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

      selectedSalaryPayment: SalaryPayment | null = null;

      error: string = '';
      errorMessage = '';
      year!: number|null;
      month!: number|null;

      publicId: any;
      submitted = false;

      passwordForm!: FormGroup;

      isVerifyingPassword = false;
      passwordVerified = false;
      showPassword: boolean = false;
      passwordError = '';

      userName!: string;
      numCard!: string;

      amountTotal = 0;
      withdrawnTotal = 0;
      cardTotal = 0;
      amountTotalClosed = 0;
      totalAmountCustomerClosed = 0;

      methodes = Object.values(SalaryPaymentMethod);
      SalaryPaymentStatus = SalaryPaymentStatus;

      totalNet = 0;
      totalNetYear = 0;
      totalNetMonth = 0;

      selectedSalaryMonth = new Date().toISOString().substring(0, 7);
      // Exemple : "2026-09"

      userId: number | null = null;
      contractPublicId: string | null = null;

      dataTable: any;

      currentUserId!: number;
      currentUserLastName!: string;
      currentUserFirstName!: string;

      payment: SalaryPayment = {
        userId: 0,
        salaryMonth: null,
        grossAmount: null,
        deduction: null,
        indemnity: null,
        paymentDate: '',
        paymentMethod: null,
        description: '',
        notes: ''
      };

      statusInfo = true;

      setting$ = this.settingService.setting$;
      isAdmin$ = this.authService.isAdmin$;
      isSupAdmin$ = this.authService.isSupAdmin$

      constructor(
        private titleService: Title,
        private fb: FormBuilder,
        private paymentService: SalaryPaymentService,
        private userService: UserService,
        private settingService: SettingService,
        private authService: AuthService,
        private contractService: ContractService
      ) {
        this.settingService.setting$.subscribe(setting => {
          if (setting?.nameApp) {
            this.titleService.setTitle(`Paiments | ${setting.nameApp}`);
          }
        });
      }

      ngOnInit(): void {
        this.fetchSalaryPayments();
        this.getUsers();
        this.loadPaymentsByYearCount();
        this.resetPaymentForm();
        this.loadTotalNet();
        this.initPassword();

        // Charger automatiquement les utilisateurs non payés
        // pour le mois courant
        this.loadUsersNotPaid();
      }

      private resetPaymentForm() {
        this.payment = {
          userId: 0,
          salaryMonth: null,
          grossAmount: null,
          deduction: null,
          indemnity: null,
          paymentDate: '',
          paymentMethod: null,
          description: '',
          notes: ''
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

      openDeleteModal(payment: SalaryPayment){
        this.selectedSalaryPayment = payment;
        this.showModal('deleteModal');

      }

      openDetailModal(payment: SalaryPayment){
        this.selectedSalaryPayment = payment;
        this.showModal('detailModal');
      }

      openStatPayment(){
        this.year = null;
        this.showModal('statModal');
      }

      onYearChange(card: globalThis.Event) {

          this.month = null;

          const value = (card.target as HTMLSelectElement).value;

          if (value !== null) {

            this.year = Number(value);

            this.loadPaymentsByYear(this.year);
            this.loadTotalNetByYear(this.year);

          } else {
            this.year = 0;
          }
      }

      onMonthChange(event: globalThis.Event) {

          const value = (event.target as HTMLSelectElement).value;

          if (value !== null) {

            this.month = Number(value);

            this.loadPaymentsByMonth(this.year!, this.month);
            this.loadTotalNetByMonth(this.year!, this.month);

          } else {
            this.year = 0;
          }
      }

      loadPaymentsByYear(year: number): void {

        this.paymentService.findAllByYear(year)
          .subscribe({
            next: (data) => {
              this.paymentsStat = data;
            },
            error: (error) => {
              console.error('Erreur lors du chargement des paiement', error);
            }
          });
      }

      loadPaymentsByMonth(year: number, month: number): void {

        this.paymentService.findByMonth(year, month)
          .subscribe({
            next: (data) => {
              this.paymentsStat = data;
            },
            error: (error) => {
              console.error('Erreur lors du chargement des cartes', error);
            }
          });
      }

      loadPaymentsByYearCount(): void {
        this.paymentService.countPaymentsByYear().subscribe({
          next: (data) => {
            this.paymentsByYearCount = data;
          },
          error: (error) => {
            console.error(
              'Erreur lors du chargement des statistiques',
              error
            );
          }
        });
      }

      onContractChange(event: Event): void {

        const value = (event.target as HTMLSelectElement).value;

        // Réinitialiser les données liées au contrat/mois
        this.contractPublicId = null;
        //this.month = null;
        this.yearMonths = [];

        if (!value) {
          this.userId = null;
          this.contracts = [];
          this.submitted = false;
          return;
        }

        this.userId = Number(value);

        this.userService.getUserById(this.userId).subscribe({
          next: (user) => {

            if (!user.publicId) {
              this.contracts = [];
              return;
            }

            this.loadContracts(user.publicId);
          },

          error: (err) => {
            console.error('Erreur lors du chargement de l’utilisateur :', err);
            this.contracts = [];
          }
        });
      }

      loadContracts(userPublicId: string){
        this.contractService.getContractsByUser(userPublicId).subscribe({
              next: (data) => {
                this.contracts = data;
              },
              error: (err) => {
                console.error('Erreur lors du chargement des contrats :', err);
                this.contracts = [];
              }
        });
      }

      deleteSalaryPayment(publicId: string){

        if (!this.authService.isAdmin()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        this.paymentService.delete(publicId).subscribe({
          next: ()=>{
              this.hideModal('deleteModal')

              // Mise à jour du tableau principal
              this.fetchSalaryPayments();

              // Rchargement les cartes
              this.loadSalaryPayments();
          },
          error: err => this.error = err.message
        });
      }

      onUnpaidMonthChange(event: Event): void {

        const value = (event.target as HTMLSelectElement).value;

        // Réinitialiser le mois sélectionné
        this.payment.salaryMonth = null;
        //this.unpaidMonthsStat = [];

        if (!value) {
          this.contractPublicId = null;
          this.yearMonths = [];
          return;
        }

        this.contractPublicId = value;
        this.loadMonths(value);
        this.getGrossAmountContract(value);

      }

      loadMonths(contratPublicId: string){
        this.contractService.getContractsMonths(contratPublicId).subscribe({
          next: (data) => {
            this.yearMonths = data;
          },

          error: (err) => {
            console.error('Erreur lors du chargement des mois :', err);
            this.yearMonths = [];
          }
        });
      }

      getGrossAmountContract(contractPublicId: string){
        this.contractService.getContractById(contractPublicId).subscribe({
          next: (data) =>{
            this.payment.grossAmount = data.monthlySalary;
          },

          error: (err) => {
            console.error('Erreur lors du chargement du contrat :', err);
            this.yearMonths = [];
          }
        })
      }



      fetchSalaryPayments(): void {
        this.paymentService.getCountPaymentsByUser().subscribe({
          next: (data) => {
            this.usersCount = data;

            // Récupérer le nombre de paiements PENDING pour chaque utilisateur
            const requests = this.usersCount.map(user =>
              this.getPendingPaymentsCount(user.userId).pipe(
                catchError(() => of(0)),
                map(count => ({
                  user,
                  pendingCount: count
                }))
              )
            );

            forkJoin(requests).subscribe({
              next: (results) => {

                // Détruire l'ancienne instance
                if ($.fn.DataTable.isDataTable('#datatablesSimple')) {
                  $('#datatablesSimple').DataTable().destroy();
                }

                const rows = results.map(({ user, pendingCount }) => {
                  let actionStatus = `
                    <span>
                      0
                    </span>
                  `;

                  if(pendingCount > 0 ){
                    actionStatus = `
                    <b class="text-warning">
                      ${ pendingCount }
                    </b>`;
                  }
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
                  `;
                  return [
                    `${user.userLastName ?? ''} ${user.userFirstName ?? ''}`.trim(),
                    user.paymentCount ?? 0,
                    actionStatus,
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
                      targets: [1,2, 3],
                      className: 'text-center'
                    }
                  ]
                });

                console.log(
                  'DataTable actualisé avec',
                  results.length,
                  'utilisateurs'
                );

                this.initDataTableEvents();
              },
              error: (err) => {
                this.error = err.message;
              }
            });
          },
          error: (err) => {
            this.error = err.message;
          }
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
              this.openCardsModal(userCount?.userId, userCount?.userLastName, userCount?.userFirstName);
            }
          }
        );
      }

      openCardsModal(userId: number, userLastName: string, userFirstName: string){

        this.currentUserId = userId;
        this.currentUserLastName = userLastName;
        this.currentUserFirstName = userFirstName;

        this.loadSalaryPayments();

      }

      loadSalaryPayments() {

        this.userName = `${this.currentUserLastName ?? ''} ${this.currentUserFirstName ?? ''}`.trim();

        this.paymentService.findByUser(this.currentUserId).subscribe({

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
              }else if( payment.status == SalaryPaymentStatus.CANCELLED){
                statutHtml =  `
                  <span class="card-status status-closed">
                    <i class="fa fa-lock"></i>
                    Annulé
                  </span> `;
              }else{
                statutHtml = `
                  <span class="card-status status-active">
                    <button
                      type="button"
                      class="btn btn-sm btn-outline-primary check-password-btn"
                      data-id="${payment.publicId}">
                        <i class="fa fa-hourglass-half"></i>
                       En attente
                    </button>
                  </span>
                  `;
              }

              // --------------------------------------------------
              // NET du salaire
              // --------------------------------------------------
              let netAmountHtml =  `
                <span class="card-status status-active">
                 ${payment.netAmount}
                </span> `;
              // --------------------------------------------------
              // Actions
              // --------------------------------------------------

              let actionsHtml = `
                <div class="d-flex justify-content-center gap-1">

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-info detail-btn"
                    data-id="${payment.publicId}"
                    title="Modifier">
                    <i class="fa fa-eye"></i>
                  </button>


                  <button
                    type="button"
                    class="btn btn-sm btn-outline-warning update-btn"
                    data-id="${payment.publicId}"
                    title="Modifier">
                    <i class="fa fa-pencil"></i>
                  </button>

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-danger check-password-btn"
                    data-id="${payment.publicId}"
                    title="Verifier"
                    disabled>
                    <i class="fa fa-check-circle"></i>
                  </button>

                </div>
              `;

              if (payment.status == SalaryPaymentStatus.PENDING){
                actionsHtml = `
                <div class="d-flex justify-content-center gap-1">

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-info detail-btn"
                    data-id="${payment.publicId}"
                    title="Modifier">
                    <i class="fa fa-eye"></i>
                  </button>


                  <button
                    type="button"
                    class="btn btn-sm btn-outline-warning update-btn"
                    data-id="${payment.publicId}"
                    title="Modifier">
                    <i class="fa fa-pencil"></i>
                  </button>

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-danger check-password-btn"
                    data-id="${payment.publicId}"
                    title="Verifier">
                    <i class="fa fa-check-circle"></i>
                  </button>

                </div>
              `;
              }


              // --------------------------------------------------
              // Ligne DataTable
              // --------------------------------------------------
              return [
                payment.salaryMonth ?? '',
                payment.grossAmount ?? '',
                payment.deduction ?? '',
                payment.indemnity ?? '',
                payment.paymentMethod ?? '',
                netAmountHtml,
                statutHtml,
                pdfHtml,
                actionsHtml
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

            this.showModal('paymentsModal');
          },

          error: (err) => {
            console.error('Erreur lors du chargement des paiements :', err);
          }
        });
      }



      private initDataTableEventPayments(): void {

        // Supprimer les anciennes payments
        $('#paymentsTable tbody').off('click', '.download-btn');
        $('#paymentsTable tbody').off('click', '.check-password-btn');
        $('#paymentsTable tbody').off('click', '.detail-btn');
        $('#paymentsTable tbody').off('click', '.delete-btn');
        $('#paymentsTable tbody').off('click', '.update-btn');

        // DOWNLOAD
        $('#paymentsTable tbody').on(
          'click',
          '.download-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            this.downloadPdf(publicId);
          }
        );


        // CHECK
        $('#paymentsTable tbody').on(
          'click',
          '.check-password-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const payment = this.payments.find(
              c => c.publicId === publicId
            );

            if (payment) {
              this.openCheckPasswordModal(payment);
            }
          }
        );


        // DETAIL
        $('#paymentsTable tbody').on(
          'click',
          '.detail-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const payment = this.payments.find(
              c => c.publicId === publicId
            );

            if (payment) {
              this.openDetailModal(payment);
            }
          }
        );

        // DELETE
        $('#paymentsTable tbody').on(
          'click',
          '.delete-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const payment = this.payments.find(
              c => c.publicId === publicId
            );

            if (payment) {
              this.openDeleteModal(payment);
            }
          }
        );

        // DELETE
        $('#paymentsTable tbody').on(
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

      getUsers(){
        this.userService.getUsers().subscribe({
          next: (data) => this.users = data,
          error: (err) => console.log(err)
        });
      }

      openAddModal(){
        this.resetPaymentForm();
        this.userId = 0;
        this.errorMessage = '';
        this.contractPublicId = null;
        this.showModal('addPaymentModal');
      }

      addPayment(form: NgForm){

        if (!this.authService.isAdmin()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        this.paymentService.create(this.payment).subscribe({
          next: () => {
            // Réinitialisation complète du formulaire
            form.resetForm();

            this.resetPaymentForm();

            this.statusInfo = true;
            this.fetchSalaryPayments();
            this.showModal('infoModal');
          },
          error: (err) => {

            console.log(err);

            this.errorMessage = err.error;

          }
        });
      }

      openUpdateModal(publicId: string){
        this.paymentService.findByPublicId(publicId).subscribe({
          next:data => {
            this.publicId = data.publicId;
            this.userId = data.userId;
            this.errorMessage = '';
            this.payment = { ...data };

            this.userService.getUserById(this.userId).subscribe({
              next: (user) => {

                if (!user.publicId) {
                  this.contracts = [];
                  return;
                }

                this.loadContracts(user.publicId);
                this.fetContractByUserAndMonth(data.userId, data.salaryMonth!);
                this.showModal('updatePaymentModal');
              },
              error: (err) => console.log(err)
             });
          },
          error: (err) => console.log(err)
        });
      }

      updSalaryPayment(form: NgForm) {

        if (!this.authService.isAdmin()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        if (form.invalid) {
          return;
        }

        this.paymentService.update(this.publicId, this.payment).subscribe({
          next: () => {
            this.statusInfo = false;
            this.fetchSalaryPayments();
            this.loadSalaryPayments();
            this.showModal('infoModal');
          },
          error: (err) => {

            console.log(err);

            this.errorMessage = err.error;

          }
        });
      }

      /**
       * Récuperer le contrat d'un utilisateur à partir du mois
       */

      fetContractByUserAndMonth(userId: number, month:string){
        this.contractService.getContractByUserAndMonth(userId, month).subscribe({
          next: (data)=> {
            this.contractPublicId = data.publicId!;
            this.loadMonths(data.publicId!);
          },
          error: (err) => console.log(err)
        })
      }

      /**
       * Ouvrir la modale d'ajout
       */
      openStatModal(): void {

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
                this.openValidateModal(this.selectedSalaryPayment!);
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

      openCheckPasswordModal(payment: SalaryPayment){

        this.passwordVerified = false;
        this.initPassword();
        this.selectedSalaryPayment = payment;
        this.showModal('checkPasswordModal');
      }

      openValidateModal(payment: SalaryPayment){
        this.selectedSalaryPayment = payment;
        this.showModal('statusModal');
      }

      updateValidatePayment(publicId: string, status: SalaryPaymentStatus){

        if (!this.authService.isSupAdmin()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        this.paymentService.updateStatus(publicId, status).subscribe({
          next: ()=>{

              this.hideModal('statusModal');

              // Mise à jour du tableau principal
              this.fetchSalaryPayments();

              // Rchargement les évènements
              this.loadSalaryPayments();
            },
          error: err => this.error = err.message
        });
      }


      loadTotalNet(): void {

        this.paymentService
          .sumAllNetAmount()
          .subscribe({
            next: (value) => {
              this.totalNet = value;
            },
            error: (error) => {
              console.error(
                'Erreur somme totale:',
                error
              );
            }
          });

      }


      loadTotalNetByYear(year: number): void {

        this.paymentService
          .sumNetAmountByYear(year)
          .subscribe({
            next: (value) => {
              this.totalNetYear = value;
            },
            error: (error) => {
              console.error(
                'Erreur somme année:',
                error
              );
            }
          });

      }


      loadTotalNetByMonth(year: number, month: number): void {

        this.paymentService
          .sumNetAmountByMonth(
            year,
            month
          )
          .subscribe({
            next: (value) => {
              this.totalNetMonth = value;
            },
            error: (error) => {
              console.error(
                'Erreur somme mois:',
                error
              );
            }
          });

      }


      loadUsersNotPaid(): void {

        if (!this.selectedSalaryMonth) {
          this.usersNotPaid = [];
          return;
        }

        const [year, month] = this.selectedSalaryMonth.split('-');

        this.userService.findUsersNotPaidForMonth(
          Number(year),
          Number(month)
        ).subscribe({
          next: (users) => {
            this.usersNotPaid = users;

            console.log(
              `Utilisateurs non payés pour ${this.selectedSalaryMonth}:`,
              users
            );
          },
          error: (error) => {
            console.error(
              'Erreur lors du chargement des utilisateurs non payés',
              error
            );

            this.usersNotPaid = [];
          }
        });
      }

      /*
      * Format du mois
      */
      getFormattedSalaryMonth(): string {
        if (!this.selectedSalaryMonth) {
          return '';
        }

        const [year, month] = this.selectedSalaryMonth.split('-');

        const date = new Date(Number(year), Number(month) - 1, 1);

        return date.toLocaleDateString('fr-FR', {
          month: 'long',
          year: 'numeric'
        }).replace(/^./, char => char.toUpperCase());
      }

      getPendingPaymentsCount(userId: number): Observable<number> {
        return this.paymentService.countPendingPaymentsUser(userId);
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


      private showModal(id: string) {
        $('#' + id).modal('show');
      }

      private hideModal(id: string) {
        $('#' + id).modal('hide');
      }
}
