import { Component } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { Router } from '@angular/router';
import { NgForm } from '@angular/forms';
import { AuthService } from 'src/app/services/authentication/auth.service';
import { SettingService } from 'src/app/services/setting/setting.service';
import { Setting } from 'src/app/core/models/Setting';

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  styleUrls: [ './register.component.css']
})
export class RegisterComponent {
  setting!: Setting;
  registerData = {
    username: '',
    email: '',
    password: '',
    confirmPassword: ''
  };

  loginData = {
    username: '',
    password: ''
  };

  loginError = '';
  loginSuccess = '';

  errorMessage = '';
  successMessage = '';

  setting$ = this.settingService.setting$;

  constructor(
    private titleService: Title,
    private authService: AuthService,
    private settingService: SettingService,
    private router: Router
  ) {
    this.settingService.setting$.subscribe(setting => {
      if (setting?.nameApp) {
        this.titleService.setTitle(`Inscription| ${setting.nameApp}`);
      }
    });
  }

  register(form: NgForm): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (form.invalid) {
      return;
    }

    if (this.registerData.password !== this.registerData.confirmPassword) {
      this.errorMessage = 'Les mots de passe ne correspondent pas';
      return;
    }

    this.authService.existenceUsername(this.registerData.username).subscribe({
      next: (exists: boolean) => {
        if (exists) {
          this.errorMessage = 'Ce nom utilisateur existe déjà';
          return;
        }

        this.authService.register(this.registerData).subscribe({
          next: (response) => {
            this.successMessage =
              'Inscription réussie. Votre compte sera activé prochainement.';

            form.resetForm();

            this.registerData = {
              username: '',
              email: '',
              password: '',
              confirmPassword: ''
            };
          },
          error: (err) => {
            this.errorMessage =
              err.error?.message || "Erreur lors de l'inscription";
          }
        });
      },
      error: (err) => {
        this.errorMessage =
          'Impossible de vérifier le nom utilisateur.';
      }
    });
  }
}
