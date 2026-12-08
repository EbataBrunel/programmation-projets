
import { Component, OnInit } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { Title } from '@angular/platform-browser';
import { Observable } from 'rxjs';

import { AuthService } from 'src/app/services/authentication/auth.service';
import { SettingService } from 'src/app/services/setting/setting.service';
import { UserService } from 'src/app/services/user/user.service';
import { ContractService } from 'src/app/services/contract/contract.service';
import { HttpErrorResponse } from '@angular/common/http';
import { IdleTimeoutService } from 'src/app/services/idle-timeout/idle-timeout.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit {

  form!: FormGroup;
  errorMessage = '';

  setting$ = this.settingService.setting$;

  constructor(
    private fb: FormBuilder,
    private titleService: Title,
    private authService: AuthService,
    private settingService: SettingService,
    private userService: UserService,
    private contractService: ContractService,
    private router: Router,
    private idleTimeoutService: IdleTimeoutService
  ) {
    this.settingService.setting$.subscribe(setting => {
      if (setting?.nameApp) {
        this.titleService.setTitle(`Login | ${setting.nameApp}`);
      }
    });
  }

  ngOnInit(): void {
    this.form = this.fb.group({
      username: ['', Validators.required],
      password: ['', Validators.required]
    });
  }

  login(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.errorMessage = '';

    this.authService.login(this.form.value).subscribe({
      next: (res) => {

        // Enregistrer le token
        localStorage.setItem('token', res.token);

        // Enregistrer les rôles
        this.authService.setRoles(res.roles);

        // Récupérer les informations de l'utilisateur
        this.userService.getUserByUsername(res.username).subscribe({
          next: (user) => {

            if (user.id == null) {
              this.errorMessage =
                "Impossible de récupérer l'identifiant de l'utilisateur.";
              return;
            }

            // Refuser la connexion aux clients
            if (!user.enabled) {
              this.errorMessage =
                'Votre droit ne vous permet pas de vous connecter.';
              return;
            }

            // Vérifier si l'utilisateur possède un contrat actif
            this.existenceContract(user.id).subscribe({
              next: (hasContract) => {

                // Vérifier si le compte est activé
                if (!user.enabled) {
                  this.errorMessage = 'Votre compte est désactivé.';
                  return;
                }

                if (!hasContract) {
                  this.errorMessage =
                    'Votre contrat est terminé ou inexistant, impossible de se connecter.';
                  return;
                }

                // Connexion autorisée
                this.authService.setCurrentUser(user);

                // Démarrer le compteur d'inactivité
                this.idleTimeoutService.startWatching(() => {
                  this.logout();
                  this.router.navigate(['/login']);
                });

                this.router.navigate(['/dashboard']);
              },

              error: () => {
                this.errorMessage =
                  "Impossible de vérifier l'existence du contrat.";
              }
            });
          },

          error: (err: HttpErrorResponse) => {
            console.error('Erreur récupération utilisateur :', err);
            console.error('Statut HTTP :', err.status);
            console.error('Réponse backend :', err.error);
            console.error('Username recherché :', res.username);

            this.errorMessage =
              `Erreur de récupération utilisateur (HTTP ${err.status}).`;
          }
        });
      },

      error: () => {
        this.errorMessage =
          'Nom d’utilisateur ou mot de passe incorrect.';
      }
    });
  }

  /**
   * Vérifie si un utilisateur possède un contrat actif.
   */
  existenceContract(userId: number): Observable<boolean> {
    return this.contractService.hasActiveContract(userId);
  }

  logout(): void {
    this.idleTimeoutService.stopWatching();
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
