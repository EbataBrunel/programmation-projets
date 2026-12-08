import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Title } from '@angular/platform-browser';
import { CustomerService } from 'src/app/services/customer/customer.service';
import { SettingService } from 'src/app/services/setting/setting.service';
import { ChangePasswordRequest } from 'src/app/core/models/ChangePasswordRequest';

declare var $: any;

@Component({
  selector: 'app-profile-customer',
  templateUrl: './profile-customer.component.html',
  styleUrls: ['./profile-customer.component.css']
})
export class ProfileCustomerComponent {

  passwordForm!: FormGroup
  errorMessage = '';

  setting$ = this.settingService.setting$;
  customer$ = this.customerService.customer$;

  constructor(
    private titleService: Title,
    private customerService: CustomerService,
    private settingService: SettingService,
    private fb: FormBuilder
  ) {
      this.settingService.setting$.subscribe(setting => {
        if (setting?.nameApp) {
          this.titleService.setTitle(`Profil | ${setting.nameApp}`);
        }
      });
  }

  ngOnInit() {
    this.initForm();
  }

  initForm(){
    this.passwordForm = this.fb.group({
      oldPassword: ['', Validators.required],
      newPassword: ['', [Validators.required, Validators.minLength(8)]],
      confirmPassword: ['', Validators.required]
    });
  }

  openChangePasswordModal(){
    this.showModal('openChangePasswordModal');
  }

  changePassword() {

    this.errorMessage = '';

    if (this.passwordForm.invalid) {
      return;
    }

    this.customer$.subscribe({
      next: (customer) => {

        if (!customer || !customer.publicId) {
          console.error('Aucun client connecté.');
          return;
        }

        const customerPublicId = customer.publicId;

        console.log('ID du client connecté :', customerPublicId);

        this.customerService.changePassword(customerPublicId, this.passwordForm.value as ChangePasswordRequest)
          .subscribe({
            next: () => {
              this.passwordForm.reset();
              this.hideModal('openChangePasswordModal');
              this.showModal('infoModal');
          },
          error: (error) => {
            this.errorMessage =
            error.error?.message ||
            error.error?.error ||
            'Une erreur est survenue lors du changement de mot de passe.';
          }
        });

      },
        error: err => {
        console.error('Erreur récupération client :', err);
      }
    })

  }


  private showModal(id: string) {
    $('#' + id).modal('show');
  }

  private hideModal(id: string) {
    $('#' + id).modal('hide');
  }
}
