import { Component } from '@angular/core';
import { NgForm } from '@angular/forms';
import { Title } from '@angular/platform-browser';
import { DATATABLE_FR } from 'src/app/core/config/datatable-fr';
import { ContractStatus } from 'src/app/core/enum/ContractStatus';
import { ContractType } from 'src/app/core/enum/ContractType';
import { Contract } from 'src/app/core/models/Contract';
import { User } from 'src/app/core/models/User';
import { UserContractCount } from 'src/app/core/models/UserContractCount';
import { AuthService } from 'src/app/services/authentication/auth.service';
import { ContractService } from 'src/app/services/contract/contract.service';
import { SettingService } from 'src/app/services/setting/setting.service';
import { UserService } from 'src/app/services/user/user.service';

declare var $: any;

@Component({
  selector: 'app-contract',
  templateUrl: './contract.component.html',
  styleUrls: ['./contract.component.css']
})
export class ContractComponent {
      contracts: Contract[] = [];
      contractsStat: Contract[] = [];
      usersCount: UserContractCount[] = [];
      users: User[] = [];

      usersNotPaid: User[] = [];

      selectedContract: Contract | null = null;

      error: string = '';
      errorMessage = '';

      publicId: any;

      userName!: string;
      numCard!: string;

      contratTypes = Object.values(ContractType);
      contractType = ContractType;

      contrattype: string | null = null;

      typeContract: string | null = null;

      selectedSalaryMonth = new Date().toISOString().substring(0, 7);
      // Exemple : "2026-09"



      dataTable: any;

      currentUserPublicId!: string;
      currentUserLastName!: string;
      currentUserFirstName!: string;

      contract: Contract = {
        userId: 0,
        monthlySalary: null,
        startDate: '',
        endDate: '',
        contractType: null
      };

      statusInfo = true;

      setting$ = this.settingService.setting$;
      isAdmin$ = this.authService.isAdmin$;
      isSupAdmin$ = this.authService.isSupAdmin$

      constructor(
        private titleService: Title,
        private contractService: ContractService,
        private userService: UserService,
        private settingService: SettingService,
        private authService: AuthService
      ) {
        this.settingService.setting$.subscribe(setting => {
          if (setting?.nameApp) {
            this.titleService.setTitle(`Contrats | ${setting.nameApp}`);
          }
        });
      }

      ngOnInit(): void {
        this.fetchContracts();
        this.getUsers();
        this.resetContractForm();
      }

      private resetContractForm() {
        this.contract = {
          userId: 0,
          monthlySalary: null,
          startDate: '',
          endDate: '',
          contractType: null
        };
      }

      openDeleteModal(contract: Contract){
        this.selectedContract = contract;
        this.showModal('deleteModal');

      }

      openDetailModal(contract: Contract){
        this.selectedContract = contract;
        this.showModal('detailModal');
      }

      openStatContract(){
        //this.year = null;
        this.showModal('statModal');
      }

      onContractTypeChange(event: Event): void {
        const value = (event.target as HTMLSelectElement).value;
        if (value) {
          this.contrattype = value;
          this.loadContractsByType(value as ContractType);
        }
        else {
          this.contrattype = null;
          this.contractsStat = [];
        }
      }

      loadContractsByType(contractType: ContractType): void {

         this.contractService.getContractsByContractType(contractType).subscribe({
          next: (data) => {
            this.contractsStat = data;
            // Détruire l'ancienne instance
            if ($.fn.DataTable.isDataTable('#statTable')) {
              $('#statTable').DataTable().destroy();
            }

            const rows = this.contractsStat.map(contract => {
              // --------------------------------------------------
              // Statut du contrat
              // --------------------------------------------------
              let statusHtml = `
                <span class="card-status status-active">
                  <i class="fa fa-hourglass-half"></i>
                  En cours
                </span>`;

              if (contract.contractStatus == ContractStatus.EN_COURS) {
                statusHtml = `
                  <span class="card-status card-activate">
                    <i class="fa fa-hourglass-half"></i>
                    En cours
                  </span>`;
              }
              else if (contract.contractStatus == ContractStatus.ARRIVE_A_ECHEANCE) {
                statusHtml = `
                  <span class="card-status card-abandoned">
                    <i class="fa fa-exclamation-triangle"></i>
                    Arrivé à échéance
                  </span>`;
              }
              else {
                statusHtml = `
                  <span class="card-status status-closed">
                    <i class="fa fa-check-circle"></i>
                    Terminé
                  </span>`;
              }


              // --------------------------------------------------
              // Type du contrat
              // --------------------------------------------------
              let typeHtml = `
                <span class="card-status status-active">
                  <i class="fa fa-clock"></i>
                  En attente
                </span>`;

              if (contract.contractType == ContractType.CDI) {
                typeHtml = `
                  <span class="card-status card-activate">
                    <i class="fa fa-check-circle"></i>
                    CDI
                  </span>`;
              }
              else if (contract.contractType == ContractType.CDD) {
                typeHtml = `
                  <span class="card-status status-closed">
                    <i class="fa fa-file"></i>
                    CDD
                  </span>`;
              }
              else if (contract.contractType == ContractType.STAGE) {
                typeHtml = `
                  <span class="card-status status-activate">
                    <i class="fa fa-graduation-cap"></i>
                    STAGE
                  </span>`;
              }
              else {
                typeHtml = `
                  <span class="card-status status-pending">
                    <i class="fa fa-refresh"></i>
                    ALTERNANCE
                  </span>`;
              }
              // --------------------------------------------------
              // Ligne DataTable
              // --------------------------------------------------
              return [
                `${contract.userLastName ?? ''} ${contract.userFirstName ?? ''}`.trim(),
                contract.monthlySalary ?? '',
                contract.startDate
                  ? new Date(contract.startDate).toLocaleDateString('fr-FR', {
                    day: '2-digit',
                    month: '2-digit',
                    year: 'numeric'
                  })
                : '',
                contract.endDate
                  ? new Date(contract.endDate).toLocaleDateString('fr-FR', {
                    day: '2-digit',
                    month: '2-digit',
                    year: 'numeric'
                  })
                : '',
                statusHtml,
                typeHtml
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
                              targets: 0,
                              className: 'text-start'
                          },
                          {
                              targets: [1,5],
                              className: 'text-center'
                          }
                      ]
            });

            console.log(
              'DataTable actualisé avec',
              this.usersCount.length,
              'contrats'
            );

            // Brancher les événements sur les boutons
            this.initDataTableEvents();
          },
          error: err => this.error = err.message
        });

        this.contractService.getContractsByContractType(contractType)
          .subscribe({
            next: (data) => {
              this.contractsStat = data;
            },
            error: (error) => {
              console.error('Erreur lors du chargement des paiement', error);
            }
          });
      }



      deleteContract(publicId: string){

        if (!this.authService.isAdmin()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        this.contractService.deleteContract(publicId).subscribe({
          next: ()=>{
              this.hideModal('deleteModal')

              // Mise à jour du tableau principal
              this.fetchContracts();

              // Rchargement les cartes
              this.loadContracts();
          },
          error: err => this.error = err.message
        });
      }

      fetchContracts(): void {

        this.contractService.getCountContractsByUser().subscribe({
          next: (data) => {
            this.usersCount = data;

            // Détruire l'ancienne instance
            if ($.fn.DataTable.isDataTable('#datatablesSimple')) {
              $('#datatablesSimple').DataTable().destroy();
            }

            const rows = this.usersCount.map(user => [
              `${user.userLastName ?? ''} ${user.userFirstName ?? ''}`.trim(),
              user.contractCount ?? '',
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
              this.openContractsModal(userCount?.userPublicId, userCount?.userLastName, userCount?.userFirstName);
            }
          }
        );
      }

      openContractsModal(userPublicId: string, userLastName: string, userFirstName: string){

        this.currentUserPublicId = userPublicId;
        this.currentUserLastName = userLastName;
        this.currentUserFirstName = userFirstName;
        this.loadContracts();

      }

      loadContracts() {

        this.userName = `${this.currentUserLastName ?? ''} ${this.currentUserFirstName ?? ''}`.trim();

        this.contractService.getContractsByUser(this.currentUserPublicId).subscribe({

          next: (data) => {

            this.contracts = data;

            // Détruire l'ancienne instance DataTable
            if ($.fn.DataTable.isDataTable('#contractsTable')) {
              $('#contractsTable').DataTable().clear().destroy();
            }

            const rows = this.contracts.map(contract => {



              // --------------------------------------------------
              // Télécharger le pdf
              // --------------------------------------------------
              let pdfHtml =  `
                <button
                  type="button"
                  class="btn btn-sm btn-outline-dark download-btn"
                      data-id="${contract.publicId}">
                        <i class="fa fa-download"></i>
                </button>`;

              // --------------------------------------------------
              // Statut du contrat
              // --------------------------------------------------
              let statusHtml = `
                <span class="card-status status-active">
                  <i class="fa fa-hourglass-half"></i>
                  En cours
                </span>`;

              if (contract.contractStatus == ContractStatus.EN_COURS) {
                statusHtml = `
                  <span class="card-status card-activate">
                    <i class="fa fa-hourglass-half"></i>
                    En cours
                  </span>`;
              }
              else if (contract.contractStatus == ContractStatus.ARRIVE_A_ECHEANCE) {
                statusHtml = `
                  <span class="card-status card-abandoned">
                    <i class="fa fa-exclamation-triangle"></i>
                    Arrivé à échéance
                  </span>`;
              }
              else {
                statusHtml = `
                  <span class="card-status status-closed">
                    <i class="fa fa-check-circle"></i>
                    Terminé
                  </span>`;
              }


              // --------------------------------------------------
              // Type du contrat
              // --------------------------------------------------
              let typeHtml = `
                <span class="card-status status-active">
                  <i class="fa fa-clock"></i>
                  En attente
                </span>`;

              if (contract.contractType == ContractType.CDI) {
                typeHtml = `
                  <span class="card-status card-activate">
                    <i class="fa fa-check-circle"></i>
                    CDI
                  </span>`;
              }
              else if (contract.contractType == ContractType.CDD) {
                typeHtml = `
                  <span class="card-status status-closed">
                    <i class="fa fa-file"></i>
                    CDD
                  </span>`;
              }
              else if (contract.contractType == ContractType.STAGE) {
                typeHtml = `
                  <span class="card-status status-activate">
                    <i class="fa fa-graduation-cap"></i>
                    STAGE
                  </span>`;
              }
              else {
                typeHtml = `
                  <span class="card-status status-pending">
                    <i class="fa fa-refresh"></i>
                    ALTERNANCE
                  </span>`;
              }

              // --------------------------------------------------
              // Actions
              // --------------------------------------------------
              const actionsHtml = `
                <div class="d-flex justify-content-center gap-1">

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-warning update-btn"
                    data-id="${contract.publicId}"
                    title="Modifier">
                    <i class="fa fa-pencil"></i>
                  </button>

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-danger delete-btn"
                    data-id="${contract.publicId}"
                    title="Supprimer">
                    <i class="fa fa-trash"></i>
                  </button>

                </div>
              `;

              // --------------------------------------------------
              // Ligne DataTable
              // --------------------------------------------------
              return [
                contract.monthlySalary ?? '',
                contract.startDate
                  ? new Date(contract.startDate).toLocaleDateString('fr-FR', {
                    day: '2-digit',
                    month: '2-digit',
                    year: 'numeric'
                  })
                : '',
                contract.endDate
                  ? new Date(contract.endDate).toLocaleDateString('fr-FR', {
                    day: '2-digit',
                    month: '2-digit',
                    year: 'numeric'
                  })
                : '',
                statusHtml,
                typeHtml,
                pdfHtml,
                actionsHtml
              ];
            });

            // --------------------------------------------------
            // Initialisation DataTable
            // --------------------------------------------------
            this.dataTable = $('#contractsTable').DataTable({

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
              this.contracts.length,
              'contracts'
            );

            // Brancher les événements sur les boutons
            this.initDataTableEventContracts();

            this.showModal('contractsModal');
          },

          error: (err) => {
            console.error('Erreur lors du chargement des contrats :', err);
          }
        });
      }



      private initDataTableEventContracts(): void {

        // Supprimer les anciennes payments
        $('#contractsTable tbody').off('click', '.download-btn');
        $('#contractsTable tbody').off('click', '.delete-btn');
        $('#contractsTable tbody').off('click', '.update-btn');

        // DOWNLOAD
        $('#contractsTable tbody').on(
          'click',
          '.download-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            this.downloadPdf(publicId);
          }
        );

        // DELETE
        $('#contractsTable tbody').on(
          'click',
          '.delete-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const contract = this.contracts.find(
              c => c.publicId === publicId
            );

            if (contract) {
              this.openDeleteModal(contract);
            }
          }
        );

        // DELETE
        $('#contractsTable tbody').on(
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
        this.resetContractForm();
        this.errorMessage = '';
        this.showModal('addContractModal');
      }

      addContract(form: NgForm){

        if (!this.authService.isAdmin()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        this.contractService.createContract(this.contract).subscribe({
          next: () => {
            // Réinitialisation complète du formulaire
            form.resetForm();

            this.resetContractForm();

            this.statusInfo = true;
            this.fetchContracts();
            this.showModal('infoModal');
          },
          error: (err) => {

            console.log(err);

            this.errorMessage = err.error;

          }
        });
      }

      openUpdateModal(publicId: string){
        this.contractService.getContractById(publicId).subscribe({
          next:data => {
            this.publicId = data.publicId;
            this.errorMessage = '';
            this.contract = { ...data };
            this.typeContract = data.contractType;
            this.showModal('updateContractModal');
          },
          error: (err) => console.log(err)
        });
      }

      updContract(form: NgForm) {

        if (!this.authService.isAdmin()) {
          this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
          return;
        }

        if (form.invalid) {
          return;
        }
        console.log("New contact : "+this.contract);
        this.contractService.updateContract(this.publicId, this.contract).subscribe({
          next: () => {
            this.statusInfo = false;
            this.fetchContracts();
            this.loadContracts();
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


      downloadPdf(contractPublicId: string) {

        this.contractService.downloadPdfContract(contractPublicId).subscribe(blob => {

          const url = window.URL.createObjectURL(blob);

          const a = document.createElement('a');

          a.href = url;

          a.download = 'contract.pdf';

          a.click();

          window.URL.revokeObjectURL(url);

        });

      }

      onTypeContractChange(event: Event): void {

        const value = (event.target as HTMLSelectElement).value;
        if (!value){
          return;
        }

        this.typeContract = value as ContractType;

      }

      private showModal(id: string) {
        $('#' + id).modal('show');
      }

      private hideModal(id: string) {
        $('#' + id).modal('hide');
      }
}
