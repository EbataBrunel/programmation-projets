import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { AuthService } from 'src/app/services/authentication/auth.service';
import { CustomerService } from 'src/app/services/customer/customer.service';
import { SettingService } from 'src/app/services/setting/setting.service';
import { CustomerIdleTimeoutService } from 'src/app/services/customer-idle-timeout/customer-idle-timeout.service';

declare var $: any;

@Component({
  selector: 'app-customer-header',
  templateUrl: './customer-header.component.html',
  styleUrls: ['./customer-header.component.css']
})
export class CustomerHeaderComponent {

    form!: FormGroup;

    errorMessage = '';

    bgHead: any;

    setting$ = this.settingService.setting$;
    isAdmin$ = this.authService.isAdmin$;
    isSupAdmin$ = this.authService.isSupAdmin$;
    customer$ = this.customerService.customer$;

    constructor(
      private settingService: SettingService,
      private authService: AuthService,
      private customerService: CustomerService,
      private fb: FormBuilder,
      private router: Router,
      private idleTimeoutService: CustomerIdleTimeoutService
    ){}

    ngOnInit(): void {
      this.initForm();
      this.setting$.subscribe(setting => { this.bgHead = setting?.headTheme; });
    }

    initForm(){
      this.form = this.fb.group({
        username: ['', Validators.required],
        password: ['', Validators.required]
      });
    }

    customerLogin(): void {

      if (this.form.invalid) return;

      this.customerService.customerLogin(this.form.value).subscribe({
        next: customer => {

          this.initForm();

          if (customer.enabled){

            localStorage.setItem('phone', customer.phone!);

            this.customerService.setCustomer(customer);

            // Démarrer le compteur d'inactivité du client
            this.idleTimeoutService.startWatching(() => {
              this.customerLogout();
              this.router.navigate(['/home']);
            });
            this.hideModal('loginModal');

            this.router.navigate(['/db-customer']);
          } else {
            this.errorMessage = 'Votre compte est désactivé.';
          }

        },
        error: () => {
          this.errorMessage = 'Nom d’utilisateur ou mot de passe incorrect';
        }
      });
    }

    customerLogout(): void {
      this.idleTimeoutService.stopWatching();

      this.customerService.customerLogout();

      localStorage.removeItem('phone');

      this.router.navigate(['/home']);
    }

    private hideModal(id: string) {
      $('#' + id).modal('hide');
    }
}
