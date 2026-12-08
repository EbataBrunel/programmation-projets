
import { Component } from '@angular/core';
import {
  AbstractControl,
  FormBuilder,
  FormGroup,
  ValidationErrors,
  Validators
} from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Title } from '@angular/platform-browser';

import { AuthService } from 'src/app/services/authentication/auth.service';
import { SettingService } from 'src/app/services/setting/setting.service';

@Component({
  selector: 'app-reset-password',
  templateUrl: './reset-password.component.html',
  styleUrls: ['./reset-password.component.css']
})
export class ResetPasswordComponent {

  resetForm: FormGroup;

  message = '';

  request: any;

  token = '';

  setting$ = this.settingService.setting$;


  constructor(
    private fb: FormBuilder,
    private titleService: Title,
    private authService: AuthService,
    private settingService: SettingService,
    private route: ActivatedRoute
  ) {

    this.resetForm = this.fb.group(
      {
        newPassword: [
          '',
          [
            Validators.required,
            Validators.minLength(8)
          ]
        ],

        confirmPassword: [
          '',
          [
            Validators.required
          ]
        ]
      },
      {
        validators: this.passwordMatchValidator
      }
    );


    /*
     * Récupération du token présent dans l'URL
     *
     * Exemple :
     * /reset-password?token=abc123
     */
    this.route.queryParams.subscribe(params => {

      this.token = params['token'] || '';

      if (!this.token) {
        this.message =
          'Le lien de réinitialisation est invalide ou incomplet.';
      }

    });


    this.settingService.setting$.subscribe(setting => {

      if (setting?.nameApp) {

        this.titleService.setTitle(
          `Réinitialiser le mot de passe | ${setting.nameApp}`
        );

      }

    });

  }


  /**
   * Vérifie que les deux mots de passe sont identiques.
   */
  passwordMatchValidator(
    control: AbstractControl
  ): ValidationErrors | null {

    const password =
      control.get('newPassword')?.value;

    const confirmPassword =
      control.get('confirmPassword')?.value;


    if (!password || !confirmPassword) {
      return null;
    }


    return password === confirmPassword
      ? null
      : { passwordMismatch: true };

  }


  /**
   * Réinitialisation du mot de passe.
   */
  submit(): void {

    /*
     * Validation du formulaire
     */
    if (this.resetForm.invalid) {

      this.resetForm.markAllAsTouched();

      return;

    }


    /*
     * Vérification du token
     */
    if (!this.token) {

      this.message =
        'Le lien de réinitialisation est invalide ou incomplet.';

      return;

    }


    /*
     * Nettoyage du message précédent
     */
    this.message = '';


    /*
     * IMPORTANT :
     *
     * Le backend attend :
     *
     * {
     *   token: "...",
     *   password: "..."
     * }
     *
     * confirmPassword est uniquement utilisé
     * côté Angular pour la validation.
     */
    this.request = {

      token: this.token,

      password:
        this.resetForm.get('newPassword')?.value

    };


    console.log('Reset password request:', this.request);


    this.authService
      .resetPassword(this.request)
      .subscribe({

        next: () => {

          this.message =
            'Votre mot de passe a été réinitialisé avec succès.';


          this.resetForm.reset();

        },


        error: (error) => {

          console.error(
            'Erreur reset password :',
            error
          );


          if (error.status === 400) {

            this.message =
              error.error?.message ||
              'Le lien de réinitialisation est invalide ou a expiré.';

          } else {

            this.message =
              'Impossible de réinitialiser le mot de passe. Veuillez réessayer.';

          }

        }

      });

  }

}
