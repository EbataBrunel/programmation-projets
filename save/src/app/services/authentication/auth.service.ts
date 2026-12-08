
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, BehaviorSubject, map } from 'rxjs';

import { environment } from 'src/app/environments/environment';
import { UserService } from '../user/user.service';
import { User } from 'src/app/core/models/User';
import { RegisterRequest } from 'src/app/core/models/RegisterRequest';
import { AuthResponse } from 'src/app/core/models/AuthResponse';
import { ForgotPasswordRequest } from 'src/app/core/models/ForgotPasswordRequest';
import { MessageResponse } from 'src/app/core/models/MessageResponse';
import { ResetPasswordRequest } from 'src/app/core/models/ResetPasswordRequest';
import { ChangePasswordRequest } from 'src/app/core/models/ChangePasswordRequest';
import { PasswordRequest } from 'src/app/core/models/PasswordRequest';
import { IdleTimeoutService } from '../idle-timeout/idle-timeout.service';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private apiUrl = `${environment.apiUrl}/auth`;

  private rolesSubject = new BehaviorSubject<string[]>(
    this.getStoredRoles()
  );

  private currentUserSubject =
    new BehaviorSubject<User | null>(null);

  public currentUser$: Observable<User | null> =
    this.currentUserSubject.asObservable();

  roles$ = this.rolesSubject.asObservable();

  isAdmin$ = this.roles$.pipe(
    map(roles =>
      roles.includes('ROLE_ADMIN') ||
      roles.includes('ROLE_SUPADMIN')
    )
  );

  isSupAdmin$ = this.roles$.pipe(
    map(roles => roles.includes('ROLE_SUPADMIN'))
  );

  isCustomer$ = this.roles$.pipe(
    map(roles => roles.includes('ROLE_CUSTOMER'))
  );

  constructor(
    private http: HttpClient,
    private userService: UserService,
    private idleTimeoutService: IdleTimeoutService,
    private router: Router
  ) {}

  private getStoredRoles(): string[] {
    const storedRoles = localStorage.getItem('roles');

    if (!storedRoles) {
      return [];
    }

    try {
      return JSON.parse(storedRoles);
    } catch {
      return [];
    }
  }

  setRoles(roles: string[]): void {
    localStorage.setItem('roles', JSON.stringify(roles));
    this.rolesSubject.next(roles);
  }

  getRoles(): string[] {
    return this.rolesSubject.value;
  }

  isAdmin(): boolean {
    const roles = this.rolesSubject.value;

    return roles.includes('ROLE_ADMIN') ||
           roles.includes('ROLE_SUPADMIN');
  }

  isSupAdmin(): boolean {
    return this.rolesSubject.value.includes('ROLE_SUPADMIN');
  }

  isCustomer(): boolean {
    return this.rolesSubject.value.includes('ROLE_CUSTOMER');
  }

  /** Met à jour l'utilisateur connecté */
  setCurrentUser(user: User | null): void {
    this.currentUserSubject.next(user);
  }

  /** Récupère l'utilisateur actuellement connecté */
  getCurrentUsr(): User | null {
    return this.currentUserSubject.value;
  }

  register(data: RegisterRequest): Observable<any> {
    return this.http.post(`${this.apiUrl}/register`, data);
  }

  /** Vérifier l'existence du username */
  existenceUsername(username: string): Observable<boolean> {
    return this.http.get<boolean>(
      `${this.apiUrl}/exists/${encodeURIComponent(username)}`
    );
  }

  /** Récupérer l'utilisateur connecté depuis le backend */
  getCurrentUser(): Observable<AuthResponse> {
    return this.http.get<AuthResponse>(`${this.apiUrl}/me`);
  }

  /**
   * Restaure l'utilisateur après un rafraîchissement
   * de la page et redémarre le minuteur d'inactivité.
   */
  restoreCurrentUser(): void {
    const token = this.getToken();

    if (!token) {
      this.currentUserSubject.next(null);
      this.idleTimeoutService.stopWatching();
      return;
    }

    this.getCurrentUser().subscribe({
      next: (usr) => {
        this.userService.getUserByUsername(usr.userName).subscribe({
          next: (user) => {
            this.currentUserSubject.next(user);

            if (user.roles) {
              const roles = user.roles.map(role => role.name);
              this.setRoles(roles);
            }

            // Démarrer le minuteur après restauration de la session
            this.idleTimeoutService.startWatching(() => {
              this.logout();
              this.router.navigate(['/login']);
            });
          },
          error: (err) => {
            console.error(
              'Impossible de récupérer les informations utilisateur :',
              err
            );

            this.logout();
          }
        });
      },

      error: (error) => {
        console.error(
          'Impossible de restaurer la session :',
          error
        );

        this.logout();
      }
    });
  }

  login(data: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/login`, data);
  }

  /** Déconnexion manuelle ou automatique */
  logout(): void {
    this.idleTimeoutService.stopWatching();

    localStorage.removeItem('token');
    localStorage.removeItem('roles');

    this.currentUserSubject.next(null);
    this.rolesSubject.next([]);
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }

  getUsernameFromToken(): string | null {
    const token = this.getToken();

    if (!token) {
      return null;
    }

    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      return payload.sub ?? null;
    } catch {
      return null;
    }
  }

  forgotPassword(
    request: ForgotPasswordRequest
  ): Observable<MessageResponse> {
    return this.http.post<MessageResponse>(
      `${this.apiUrl}/forgot-password`,
      request
    );
  }

  resetPassword(request: ResetPasswordRequest): Observable<void> {
    return this.http.post<void>(
      `${this.apiUrl}/reset-password`,
      request
    );
  }

  changePassword(request: ChangePasswordRequest): Observable<any> {
    return this.http.put(
      `${this.apiUrl}/change-password`,
      request
    );
  }

  existsPassword(request: PasswordRequest): Observable<boolean> {
    return this.http.post<boolean>(
      `${this.apiUrl}/exists-password`,
      request
    );
  }
}
