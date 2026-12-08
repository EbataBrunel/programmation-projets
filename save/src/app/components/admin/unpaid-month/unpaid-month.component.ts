import { Component } from '@angular/core';
import { NgForm } from '@angular/forms';
import { Title } from '@angular/platform-browser';
import { DATATABLE_FR } from 'src/app/core/config/datatable-fr';
import { UnpaidMonthCount } from 'src/app/core/enum/UnpaidMonthCount';
import { Contract } from 'src/app/core/models/Contract';
import { UnpaidMonth } from 'src/app/core/models/UnpaidMonth';
import { User } from 'src/app/core/models/User';
import { UserUnpaidMonthCount } from 'src/app/core/models/UserUnpaidMonthCount';
import { AuthService } from 'src/app/services/authentication/auth.service';
import { ContractService } from 'src/app/services/contract/contract.service';
import { SettingService } from 'src/app/services/setting/setting.service';
import { UnpaidMonthService } from 'src/app/services/unpaid-month/unpaid-month.service';
import { UserService } from 'src/app/services/user/user.service';

declare var $:any;

@Component({
  selector: 'app-unpaid-month',
  templateUrl: './unpaid-month.component.html',
  styleUrls: ['./unpaid-month.component.css']
})
export class UnpaidMonthComponent {
      unpaidMonths: UnpaidMonth[] = [];
      unpaidMonthsStat: UnpaidMonth[] = [];
      usersCount:UserUnpaidMonthCount[] = [];
      contracts: Contract[] = [];
      users: User[] = [];

      yearMonths: string[] = [];
      monthsCount: UnpaidMonthCount[] = [];

      selectedUnpaidMonth: UnpaidMonth | null = null;

      error: string = '';
      errorMessage = '';

      publicId: any;
      submitted = false;

      userName!: string;
      numCard!: string;

      month: string | null = null;
      userId: number | null = null;
      contractPublicId: string | null = null;


      dataTable: any;

      currentUserPublicId!: string;
      currentUserLastName!: string;
      currentUserFirstName!: string;

      unpaidMonth: UnpaidMonth = {
        userId: 0,
        month: null,
        reason: '',
      };

      statusInfo = true;

      setting$ = this.settingService.setting$;
      isAdmin$ = this.authService.isAdmin$;
      isSupAdmin$ = this.authService.isSupAdmin$

      constructor(
        private titleService: Title,
        private unpaidServiceService: UnpaidMonthService,
        private userService: UserService,
        private settingService: SettingService,
        private authService: AuthService,
        private contractService: ContractService
      ) {
        this.settingService.setting$.subscribe(setting => {
          if (setting?.nameApp) {
            this.titleService.setTitle(`Mois impayés | ${setting.nameApp}`);
          }
        });
      }

      ngOnInit(): void {
        this.fetchUnpaidMonths();
        this.getUsers();
        this.resetUnpaidMonthForm();
        this.getCountMonths();
      }

      private resetUnpaidMonthForm() {
        this.unpaidMonth = {
          userId: 0,
          month: '',
          reason: '',
        };
      }

      openDeleteModal(unpaidMonth: UnpaidMonth){
        this.selectedUnpaidMonth = unpaidMonth;
        this.showModal('deleteModal');

      }

      openDetailModal(unpaidMonth: UnpaidMonth){
        this.selectedUnpaidMonth = unpaidMonth;
        this.showModal('detailModal');
      }

      openStatContract(){
        //this.year = null;
        this.showModal('statModal');
      }

      onContractChange(event: Event): void {

        const value = (event.target as HTMLSelectElement).value;

        // Réinitialiser les données liées au contrat/mois
        this.contractPublicId = null;
        this.month = null;
        this.yearMonths = [];
        this.unpaidMonthsStat = [];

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


      onUnpaidMonthChange(event: Event): void {

        const value = (event.target as HTMLSelectElement).value;

        // Réinitialiser le mois sélectionné
        this.unpaidMonth.month = null;
        this.unpaidMonthsStat = [];

        if (!value) {
          this.contractPublicId = null;
          this.yearMonths = [];
          return;
        }

        this.contractPublicId = value;
        this.loadMonths(value);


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

      getCountMonths(){
        this.unpaidServiceService.countByMonth().subscribe({
          next: (data) => {
            this.monthsCount = data;
          },
          error: (err) => console.log(err)
        });
      }


      onMonthChange(event: Event): void {

        const value = (event.target as HTMLSelectElement).value;
        if (!value) {
          this.month = null;
          this.unpaidMonthsStat = [];
          return;
        }

        this.month = value;
        this.loadUnpaidByMonth(value);
      }



      loadUnpaidByMonth(month: string): void {

         this.unpaidServiceService.getUnpaidMonthsByContract(month).subscribe({
          next: (data) => {
            this.unpaidMonthsStat = data;
            // Détruire l'ancienne instance
            if ($.fn.DataTable.isDataTable('#statTable')) {
              $('#statTable').DataTable().destroy();
            }

            const rows = this.unpaidMonthsStat.map(unpaid => {

              // --------------------------------------------------
              // Ligne DataTable
              // --------------------------------------------------
              return [
                `${unpaid.userLastName ?? ''} ${unpaid.userFirstName ?? ''}`.trim(),
                unpaid.month
                ? new Date(unpaid.month).toLocaleDateString('fr-FR', {
                    day: '2-digit',
                    month: '2-digit',
                    year: 'numeric'
                  })
                : '',
                unpaid.reason ?? '',
                unpaid.createdAt
                  ? new Date(unpaid.createdAt).toLocaleDateString('fr-FR', {
                    day: '2-digit',
                    month: '2-digit',
                    year: 'numeric',
                    hour: '2-digit',
                    minute: '2-digit'
                  })
                : ''
              ];
            });

            this.dataTable = $('#statTable').DataTable({
                      data: rows,
                      language: DATATABLE_FR,
                      pageLength: 10,
                      lengthMenu: [5, 10, 25, 50],
                      searching: true,
                      ordering: true,
                      destroy: true,
                      columnDefs: [
                          {
                              targets: [0,1],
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
              this.usersCount.length,
              'mois imapyés'
            );

            // Brancher les événements sur les boutons
            this.initDataTableEvents();
          },
          error: err => this.error = err.message
        });
      }



      deleteUnpaidMonth(publicId: string){

        if (!this.authService.isAdmin()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        this.unpaidServiceService.deleteUnpaidMonth(publicId).subscribe({
          next: ()=>{
              this.hideModal('deleteModal')

              // Mise à jour du tableau principal
              this.fetchUnpaidMonths();

              // Rchargement les cartes
              this.loadUnpaidMonths();
          },
          error: err => this.error = err.message
        });
      }

      fetchUnpaidMonths(): void {

        this.unpaidServiceService.getCountUnpaidMonthsByUser().subscribe({
          next: (data) => {
            this.usersCount = data;

            // Détruire l'ancienne instance
            if ($.fn.DataTable.isDataTable('#datatablesSimple')) {
              $('#datatablesSimple').DataTable().destroy();
            }

            const rows = this.usersCount.map(user => [
              `${user.userLastName ?? ''} ${user.userFirstName ?? ''}`.trim(),
              user.unpaidMonthCount ?? '',
            `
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
                              targets: 0,
                              className: 'text-start'
                          },
                          {
                              targets: 1,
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
              this.usersCount.length,
              'mois impayés'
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
              this.openUnpaidMonthsModal(userCount?.userPublicId, userCount?.userLastName, userCount?.userFirstName);
            }
          }
        );
      }

      openUnpaidMonthsModal(userPublicId: string, userLastName: string, userFirstName: string){

        this.currentUserPublicId = userPublicId;
        this.currentUserLastName = userLastName;
        this.currentUserFirstName = userFirstName;
        this.loadUnpaidMonths();

      }

      loadUnpaidMonths() {

        this.userName = `${this.currentUserLastName ?? ''} ${this.currentUserFirstName ?? ''}`.trim();

        this.unpaidServiceService.getUnpaidMonthsByUser(this.currentUserPublicId).subscribe({

          next: (data) => {

            this.unpaidMonths = data;

            // Détruire l'ancienne instance DataTable
            if ($.fn.DataTable.isDataTable('#unpaidsTable')) {
              $('#unpaidsTable').DataTable().clear().destroy();
            }

            const rows = this.unpaidMonths.map(unpaidMonth => {

              // --------------------------------------------------
              // Actions
              // --------------------------------------------------
              const actionsHtml = `
                <div class="d-flex justify-content-center gap-1">

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-warning update-btn"
                    data-id="${unpaidMonth.publicId}"
                    title="Modifier">
                    <i class="fa fa-pencil"></i>
                  </button>

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-danger check-password-btn"
                    data-id="${unpaidMonth.publicId}"
                    title="Supprimer">
                    <i class="fa fa-trash"></i>
                  </button>

                </div>
              `;

              // --------------------------------------------------
              // Ligne DataTable
              // --------------------------------------------------
              return [
                unpaidMonth.month
                  ? new Date(unpaidMonth.month).toLocaleDateString('fr-FR', {
                    day: '2-digit',
                    month: '2-digit',
                    year: 'numeric'
                  })
                : '',

                unpaidMonth.reason,
                `${unpaidMonth.adminLastName ?? ''} ${unpaidMonth.adminFirstName ?? ''}`.trim(),
                unpaidMonth.createdAt
                  ? new Date(unpaidMonth.createdAt).toLocaleDateString('fr-FR', {
                    day: '2-digit',
                    month: '2-digit',
                    year: 'numeric',
                    hour:  '2-digit',
                    minute:  '2-digit'
                  })
                : '',
                actionsHtml
              ];
            });

            // --------------------------------------------------
            // Initialisation DataTable
            // --------------------------------------------------
            this.dataTable = $('#unpaidsTable').DataTable({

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
                  className: 'text-start'
                }
              ]
            });

            console.log(
              'DataTable actualisée avec',
              this.unpaidMonths.length,
              'mois impayés'
            );

            // Brancher les événements sur les boutons
            this.initDataTableEventContracts();

            this.showModal('unpaidsModal');
          },

          error: (err) => {
            console.error('Erreur lors du chargement des contrats :', err);
          }
        });
      }



      private initDataTableEventContracts(): void {

        // Supprimer les anciennes payments
        $('#unpaidsTable tbody').off('click', '.delete-btn');
        $('#unpaidsTable tbody').off('click', '.update-btn');

        // DELETE
        $('#unpaidsTable tbody').on(
          'click',
          '.delete-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const contract = this.unpaidMonths.find(
              c => c.publicId === publicId
            );

            if (contract) {
              this.openDeleteModal(contract);
            }
          }
        );

        // DELETE
        $('#unpaidsTable tbody').on(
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
        this.resetUnpaidMonthForm();
        this.userId = 0;
        this.contractPublicId = null;
        this.contracts = [];
        this.errorMessage = '';
        this.showModal('addUnpaidMonthModal');
      }

      addUnpaidMonth(form: NgForm){

        if (!this.authService.isAdmin()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        this.unpaidServiceService.createUnpaidMonth(this.unpaidMonth).subscribe({
          next: () => {
            // Réinitialisation complète du formulaire
            form.resetForm();

            this.resetUnpaidMonthForm();

            this.contractPublicId = null;

            this.statusInfo = true;
            this.fetchUnpaidMonths();
            this.showModal('infoModal');
          },
          error: (err) => {

            console.log(err);

            this.errorMessage = err.error;

          }
        });
      }

      openUpdateModal(publicId: string){
        this.unpaidServiceService.getUnpaidMonthById(publicId).subscribe({
          next:data => {
            this.publicId = data.publicId;
            this.errorMessage = '';
            this.unpaidMonth = { ...data };
            this.fetchContracts(data.userId);
            this.fetContractByUserAndMonth(data.userId, data.month!);
            this.showModal('updateUnpaidMonthModal');
          },
          error: (err) => console.log(err)
        });
      }

      updUnpaidMonth(form: NgForm) {

        if (!this.authService.isAdmin()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        if (form.invalid) {
          return;
        }

        this.unpaidServiceService.updateUnpaidMonth(this.publicId, this.unpaidMonth).subscribe({
          next: () => {
            this.statusInfo = false;
            this.fetchUnpaidMonths();
            this.loadUnpaidMonths();
            this.showModal('infoModal');
          },
          error: (err) => {

            console.log(err);

            this.errorMessage = err.error;

          }
        });
      }

      fetchContracts(userId: number){
        this.userService.getUserById(userId).subscribe({
          next: (user) => {

            if (!user.publicId) {
              this.contracts = [];
            }

            this.loadContracts(user.publicId!);
          },

          error: (err) => {
            console.error('Erreur lors du chargement des contrats :', err);
            this.contracts = [];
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

      private showModal(id: string) {
        $('#' + id).modal('show');
      }

      private hideModal(id: string) {
        $('#' + id).modal('hide');
      }
}
