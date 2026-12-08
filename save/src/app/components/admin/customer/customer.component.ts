
import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, NgForm, Validators } from '@angular/forms';
import { Title } from '@angular/platform-browser';
import { TitleCasePipe } from '@angular/common';

import { CustomerService } from 'src/app/services/customer/customer.service';
import { SettingService } from 'src/app/services/setting/setting.service';
import { AuthService } from 'src/app/services/authentication/auth.service';

import { Customer } from 'src/app/core/models/Customer';
import { Gender } from 'src/app/core/enum/Gender';

import { DATATABLE_FR } from 'src/app/core/config/datatable-fr';
import { CustomerAdvise } from 'src/app/core/models/CustomerAdvise';
import { UserService } from 'src/app/services/user/user.service';
import { User } from 'src/app/core/models/User';
import { ContractService } from 'src/app/services/contract/contract.service';

declare var $: any;

@Component({
  selector: 'app-customer',
  templateUrl: './customer.component.html',
  styleUrls: ['./customer.component.css']
})
export class CustomerComponent implements OnInit {

  customers: Customer[] = [];
  users: User[] = [];

  error!: string;
  errorMessage = '';

  selectedCustomer: Customer | null = null;

  customerName!: string;
  publicId!: string;

  customerForm!: FormGroup;

  info = '';

  selectedFile!: File;
  photoPreview = '';

  customerAdvise: CustomerAdvise = {
    adviseId: 0
  }

  dataTable: any;

  titleCasePipe = new TitleCasePipe();

  genders = Object.values(Gender);

  setting$ = this.settingService.setting$;
  isAdmin$ = this.authService.isAdmin$;

  constructor(
    private fb: FormBuilder,
    private titleService: Title,
    private customerService: CustomerService,
    private settingService: SettingService,
    private authService: AuthService,
    private contractService: ContractService
  ) {
    this.settingService.setting$.subscribe(setting => {
      if (setting?.nameApp) {
        this.titleService.setTitle(`Clients | ${setting.nameApp}`);
      }
    });
  }

  ngOnInit(): void {
    this.initForm();
    this.fetchCustomers();
    this.getUsers();
  }

  initForm(): void {
    this.customerForm = this.fb.group({
      lastName: ['', Validators.required],
      firstName: ['', Validators.required],
      dateBirth: [null, Validators.required],
      gender: [null, Validators.required],
      phone: ['', Validators.required],
      country: ['', Validators.required],
      city: ['', Validators.required],
      borough: ['', Validators.required],
      address: ['', Validators.required],
      profession: ['', Validators.required],
      photo: ['']
    });
  }

  /**
   * Chargement des clients
   * + destruction de l'ancien DataTable
   * + réinitialisation après le rendu Angular
   */

  fetchCustomers(): void {
    this.customerService.getCustomers().subscribe({
      next: (data: Customer[]) => {

        this.customers = data;

        // Détruire l'ancienne instance
        if ($.fn.DataTable.isDataTable('#datatablesSimple')) {
          $('#datatablesSimple').DataTable().destroy();
        }

        const rows = this.customers.map(customer => {

          let enabledHtml = `
                <button
                    type="button"
                    class="btn btn-sm btn-outline-success enabled-btn"
                    data-id="${customer.publicId}"
                    title="Voir les détails">
                    <i class="fa fa-check-circle"></i>
                </button>
              `;

              if (!customer.enabled){
                enabledHtml = `
                  <button
                      type="button"
                      class="btn btn-sm btn-outline-danger enabled-btn"
                      data-id="${customer.publicId}"
                      title="Voir les détails">
                      <i class="fa fa-remove"></i>
                  </button>
                `;
              }

          let resetHTML = ``;

          if (this.authService.isAdmin() || this.authService.isAdmin() ){
            resetHTML = `
              <div class="d-flex justify-content-center gap-1">
                <button
                    type="button"
                    class="btn btn-sm btn-outline-dark reset-btn"
                    data-id="${customer.publicId}"
                    title="Réinitialiser">
                    <i class="fa fa-refresh"></i>
                </button>

                <button
                    type="button"
                    class="btn btn-sm btn-outline-dark update-advisor-btn"
                    data-id="${customer.publicId}"
                    title="Changer Conseiller">
                    <i class="fa fa-user"></i>
                </button>
              </div>
            `;
          }else{
            resetHTML = `
              <div class="d-flex justify-content-center gap-1">
                <button
                    type="button"
                    class="btn btn-sm btn-outline-dark reset-btn"
                    data-id="${customer.publicId}"
                    title="Réinitialiser"
                    disabled>
                    <i class="fa fa-refresh"></i>
                </button>
              </div>
            `;
          }

          let actionsHTML = ``;
          if (this.authService.isAdmin() || this.authService.isSupAdmin()){
            actionsHTML = `
              <div class="d-flex justify-content-center gap-1">

                <button
                  type="button"
                  class="btn btn-sm btn-outline-info detail-btn"
                  data-id="${customer.publicId}"
                  title="Voir les détails">
                  <i class="fa fa-eye"></i>
                </button>

                <button
                  type="button"
                  class="btn btn-sm btn-outline-warning update-btn"
                  data-id="${customer.publicId}"
                  title="Modifier">
                  <i class="fa fa-pencil"></i>
                </button>

                <button
                  type="button"
                  class="btn btn-sm btn-outline-danger delete-btn"
                  data-id="${customer.publicId}"
                  title="Supprimer">
                  <i class="fa fa-trash"></i>
                </button>

              </div>
            `;
          }else{
            actionsHTML = `
              <div class="d-flex justify-content-center gap-1">

                <button
                  type="button"
                  class="btn btn-sm btn-outline-info detail-btn"
                  data-id="${customer.publicId}"
                  title="Voir les détails">
                  <i class="fa fa-eye"></i>
                </button>

              </div>
            `;
          }

          return [
            customer.lastName?.toUpperCase() ?? '',
            this.titleCasePipe.transform(customer.firstName ?? ''),
            this.titleCasePipe.transform(customer.gender ?? ''),
            customer.phone ?? '',
            customer.profession ?? '',
            enabledHtml,
            resetHTML,
            actionsHTML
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
                  targets: [0, 1, 2, 3, 4],
                  className: 'text-start'
                },
                {
                  targets: [5, 6, 7],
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

      error: (err) => {
        console.error('Erreur récupération clients :', err);
        this.error = err.message;
      }
    });
  }

  private initDataTableEvents(): void {

    // Supprimer les anciens événements
    $('#datatablesSimple tbody').off('click', '.enabled-btn');
    $('#datatablesSimple tbody').off('click', '.reset-btn');
    $('#datatablesSimple tbody').off('click', '.update-advisor-btn');
    $('#datatablesSimple tbody').off('click', '.delete-btn');
    $('#datatablesSimple tbody').off('click', '.update-btn');
    $('#datatablesSimple tbody').off('click', '.detail-btn');

    // ENABLED
    $('#datatablesSimple tbody').on(
      'click',
      '.enabled-btn',
      (event: any) => {

        const publicId = $(event.currentTarget).attr('data-id');

        if (!publicId) {
          return;
        }

        const customer = this.customers.find(
          c => c.publicId === publicId
        );

        if (customer) {
          this.openUpadateEnabledModal(customer);
        }
      }
    );


    // RESET
    $('#datatablesSimple tbody').on(
      'click',
      '.reset-btn',
      (event: any) => {

        const publicId = $(event.currentTarget).attr('data-id');

        if (!publicId) {
          return;
        }

        const customer = this.customers.find(
          c => c.publicId === publicId
        );

        if (customer) {
          this.openResetPasswordModal(customer);
        }
      }
    );

    // UPDATE-ADVISOR
    $('#datatablesSimple tbody').on(
      'click',
      '.update-advisor-btn',
      (event: any) => {

        const publicId = $(event.currentTarget).attr('data-id');

        if (!publicId) {
          return;
        }

        const customer = this.customers.find(
          c => c.publicId === publicId
        );

        if (customer) {
          this.openUpdateAdvisorModal(customer);
        }
      }
    );

    // DELETE
    $('#datatablesSimple tbody').on(
      'click',
      '.delete-btn',
      (event: any) => {

        const publicId = $(event.currentTarget).attr('data-id');

        if (!publicId) {
          return;
        }

        const customer = this.customers.find(
          c => c.publicId === publicId
        );

        if (customer) {
          this.openDeleteModal(customer);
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

        const customer = this.customers.find(
          c => c.publicId === publicId
        );

        if (customer) {
          this.openDetailModal(customer);
        }
      }
    );
  }

  /**
   * Ouvrir la modale de suppression
   */
  openResetPasswordModal(customer: Customer): void {
    this.selectedCustomer = customer;
    this.showModal('resetModal');
  }

  /**
   * Ouvrir la modale de suppression
   */
  openDeleteModal(customer: Customer): void {
    this.selectedCustomer = customer;
    this.showModal('deleteModal');
  }

  /**
   * Ouvrir la modale du changement de conseiller
   */
  openUpdateAdvisorModal(customer: Customer): void {
    this.selectedCustomer = customer;
    this.errorMessage = '';

    this.customerAdvise = {
      adviseId: customer.adviseId ?? 0
    };

    this.showModal('updateAdvisorModal');
  }

  /**
   * Suppression d'un client
   */
  resetPassword(publicId: string): void {

    if (!this.authService.isAdmin()) {
      this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
      return;
    }

    this.errorMessage = '';
    this.customerService.resetPassword(publicId).subscribe({

      next: () => {
        console.log('Mot de passe rénitialisé avec succès');

        this.hideModal('resetModal');

        // Recharger la liste
        this.fetchCustomers();

        // Info
        this.info = 'Mot de passe mise à jour avec succès.';
        this.showModal('infoModal');
      },

      error: (err) => {

        console.error('Erreur réinitialisée :', err);

        this.errorMessage = err.error || err.message;
      }

    });
  }

  /**
   * Suppression d'un client
   */
  deleteCustomer(publicId: string): void {

    if (!this.authService.isSupAdmin()) {
      this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
      return;
    }

    this.errorMessage = '';

    this.customerService.deleteCustomer(publicId).subscribe({

      next: () => {

        console.log('Client supprimé avec succès');

        this.hideModal('deleteModal');

        // Recharger la liste
        this.fetchCustomers();
      },

      error: (err) => {

        console.error('Erreur suppression :', err);

        this.errorMessage = err.error || err.message;
      }

    });
  }


  /**
   * Suppression d'un client
   */
  updateAdvisor(form: NgForm): void {
    if (!this.authService.isAdmin()) {
      this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
      return;
    }

    if (form.invalid || !this.selectedCustomer?.publicId) {
      this.errorMessage = 'Veuillez sélectionner un conseiller.';
      return;
    }

    console.log('Conseiller sélectionné :', this.customerAdvise);
    console.log('Client sélectionné :', this.selectedCustomer.publicId);

    this.customerService.updateCustomerAdvisor(
      this.customerAdvise,
      this.selectedCustomer.publicId
    ).subscribe({
      next: () => {
        this.hideModal('updateAdvisorModal');
        this.fetchCustomers();
        this.info = 'Conseiller changé avec succès.';
        this.showModal('infoModal');
      },
      error: (err) => {
        console.error('Erreur lors du changement de conseiller :', err);
        this.errorMessage = err.error?.message
          ?? err.message
          ?? 'Erreur lors du changement de conseiller.';
      }
    });
  }

  /**
   * Ouvrir la modale d'ajout
   */
  openAddModal(): void {

    this.errorMessage = '';

    this.initForm();

    this.selectedFile = undefined as any;

    this.photoPreview = '';

    this.showModal('addCustomerModal');
  }

  /**
   * Ajouter un client
   */
  addCustomer(): void {

    if (!this.authService.isAdmin() && !this.authService.isCustomer()) {
      this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
      return;
    }

    this.errorMessage = '';

    const formData = new FormData();

    formData.append(
      'data',
      new Blob(
        [JSON.stringify(this.customerForm.value)],
        { type: 'application/json' }
      )
    );

    if (this.selectedFile) {
      formData.append('photo', this.selectedFile);
    }

    this.customerService.addCustomer(formData).subscribe({
      next: () => {
        console.log('Client ajouté avec succès');

        // Réinitialisation du formulaire
        this.initForm();
        this.selectedFile = undefined as any;
        this.photoPreview = '';
        this.info = 'Client enregistré avec succès.';

        // Fermer le modal d'ajout
        this.hideModal('addCustomerModal');

        // Recharger les clients depuis la base
        this.fetchCustomers();

        // Afficher le message de succès
        setTimeout(() => {
          this.showModal('infoModal');
        }, 300);
      },

      error: (err) => {
        console.error('Erreur ajout client :', err);
        this.errorMessage = err.error || err.message;
      }
    });
  }

  /**
   * Ouvrir la modale de modification
   */
  openUpdateModal(publicId: string): void {

    this.errorMessage = '';

    this.customerService.getCustomer(publicId).subscribe({

      next: (data) => {

        this.publicId = data.publicId!;

        this.photoPreview = data.photo || '';

        this.customerForm = this.fb.group({

          lastName: [
            data.lastName,
            Validators.required
          ],

          firstName: [
            data.firstName,
            Validators.required
          ],

          dateBirth: [
            data.dateBirth,
            Validators.required
          ],

          gender: [
            data.gender,
            Validators.required
          ],

          phone: [
            data.phone,
            Validators.required
          ],

          country: [
            data.country,
            Validators.required
          ],

          city: [
            data.city,
            Validators.required
          ],

          borough: [
            data.borough,
            Validators.required
          ],

          address: [
            data.address,
            Validators.required
          ],

          profession: [
            data.profession,
            Validators.required
          ],

          photo: ['']
        });

        this.showModal('updateCustomerModal');
      },

      error: (err) => {

        this.error = err.message;
      }

    });
  }

  /**
   * Modifier un client
   */
  updCustomer(): void {

    if (!this.authService.isAdmin()) {
      this.errorMessage = 'Vous n’avez pas les droits nécessaires.';
      return;
    }

    this.errorMessage = '';

    const formData = new FormData();

    if (this.selectedFile) {
      formData.append('photo', this.selectedFile);
    }

    formData.append(
      'data',
      new Blob(
        [JSON.stringify(this.customerForm.value)],
        { type: 'application/json' }
      )
    );

    this.customerService.updateCustomer(
      this.publicId,
      formData
    ).subscribe({

      next: () => {

        console.log('Client modifié avec succès');

        this.info = 'Client modifié avec succès.';

        this.hideModal('updateCustomerModal');

        // Recharger les clients
        this.fetchCustomers();

        this.showModal('infoModal');
      },

      error: (err) => {

        console.error('Erreur modification :', err);

        this.errorMessage = err.error || err.message;
      }

    });
  }

  openUpadateEnabledModal(customer: Customer): void {

    this.selectedCustomer = customer;
        this.showModal('enabledCustomerModal');
  }

  updateEnabledCustomer(publicId: string){
        this.customerService.updateEnabledCustomer(publicId).subscribe({
          next: (customer) => {
            this.fetchCustomers();
            this.info = "Droit d'accès modifié avec succès";
            this.hideModal('enabledCustomerModal');
            this.showModal('infoModal');
          },
          error: (err) => console.error(err)
        });
  }

  getUsers(){
    this.contractService.getUsersWithActiveContract().subscribe({
      next: (data) => this.users = data,
      error: (err) => console.log(err)
    });
  }

  /**
   * Ouvrir la modale de détail
   */
  openDetailModal(customer: Customer): void {

    this.selectedCustomer = customer;

    this.showModal('detailModal');
  }

  /**
   * Sélection du fichier photo
   */
  onFileSelected(event: any): void {

    if (
      event.target.files &&
      event.target.files.length > 0
    ) {

      this.selectedFile = event.target.files[0];

      const reader = new FileReader();

      reader.onload = () => {

        this.photoPreview = reader.result as string;
      };

      reader.readAsDataURL(this.selectedFile);
    }
  }

  private showModal(id: string) {
    $('#' + id).modal('show');
  }

  private hideModal(id: string) {
    $('#' + id).modal('hide');
  }
}

