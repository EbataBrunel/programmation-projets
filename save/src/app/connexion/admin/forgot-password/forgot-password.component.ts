import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Title } from '@angular/platform-browser';
import { AuthService } from 'src/app/services/authentication/auth.service';
import { SettingService } from 'src/app/services/setting/setting.service';

@Component({
selector: 'app-forgot-password',
templateUrl: './forgot-password.component.html',
styleUrls: ['./forgot-password.component.css']
})
export class ForgotPasswordComponent {

forgotForm: FormGroup;

message = '';

request: any;

setting$ = this.settingService.setting$;

constructor(
private fb: FormBuilder,
private titleService: Title,
private authService: AuthService,
private settingService: SettingService
) {

this.forgotForm = this.fb.group({

  email: [
    '',
    [
      Validators.required,
      Validators.email
    ]
  ]

});


this.settingService.setting$.subscribe(setting => {

  if (setting?.nameApp) {

    this.titleService.setTitle(
      `Mot de passe oublié | ${setting.nameApp}`
    );

  }

});

}

submit(): void {
  /*
  * Si le formulaire est invalide,
  * on affiche immédiatement les erreurs
  * de tous les champs.
  */
  if (this.forgotForm.invalid) {

    this.forgotForm.markAllAsTouched();

    return;

  }


  /*
  * On supprime l'ancien message
  * avant une nouvelle tentative.
  */
  this.message = '';


  /*
  * Préparation de la requête.
  */
  this.request = {
    email: this.forgotForm.get('email')?.value
  };


  /*
  * Appel API.
  */
  this.authService
    .forgotPassword(this.request)
    .subscribe({

      next: () => {

        this.message =
          'Un email de réinitialisation a été envoyé.';

      },

      error: () => {

        /*
        * Message volontairement neutre
        * pour ne pas révéler si l'email
        * existe dans la base de données.
        */
        this.message =
          'Si cet email existe, un lien de réinitialisation a été envoyé.';

      }

    });

  }

}
