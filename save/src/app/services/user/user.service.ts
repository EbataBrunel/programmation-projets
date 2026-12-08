import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from 'src/app/environments/environment';
import { User } from 'src/app/core/models/User';
import { Role } from 'src/app/core/models/Role';

@Injectable({
  providedIn: 'root'
})
export class UserService {

  private apiUrl = `${environment.apiUrl}/users`;

  constructor(private http: HttpClient) {}

  getUsers(): Observable<User[]> {
    return this.http.get<User[]>(`${this.apiUrl}`);
  }

  postUser(user: User): Observable<User> {
    return this.http.post<User>(`${this.apiUrl}`, user);
  }

  getUser(publicId: string): Observable<User> {
    return this.http.get<User>(`${this.apiUrl}/${publicId}`);
  }

  getUserById(userId: number): Observable<User> {
    return this.http.get<User>(`${this.apiUrl}/id/${userId}`);
  }

  getUserByUsername(username: string): Observable<User> {
    return this.http.get<User>(`${this.apiUrl}/get/${username}`);
  }

  getAllRoles(): Observable<Role[]> {
    return this.http.get<Role[]>(`${this.apiUrl}/roles`);
  }

  addRoleToUser(userPublicId: string, roleName: string): Observable<User> {
    return this.http.post<User>(
      `${this.apiUrl}/${userPublicId}/roles/${roleName}`,
      {}
    );
  }

  /**
   * Supprimer le rôle à un utilisateur
   */
  removeRoleToUser(userPublicId: string, roleName: string): Observable<User> {
    return this.http.delete<User>(
      `${this.apiUrl}/${userPublicId}/roles/${roleName}`
    );
  }

  /**
   * Utilisateurs qui ne sont pas encore payés
   * pour un mois et une année donnés.
   */
  findUsersNotPaidForMonth(
    year: number,
    month: number
  ): Observable<User[]> {

    const params = new HttpParams()
                .set('year', year)
                .set('month', month);

    return this.http.get<User[]>(
      `${this.apiUrl}/not-paid`,
      { params }
    );
  }

  /**
   * Utilisateurs qui ne sont pas encore payés
   * pour le mois courant.
   */
  findUsersNotPaidForCurrentMonth(): Observable<User[]> {

    return this.http.get<User[]>(
      `${this.apiUrl}/not-paid/current`
    );
  }

  /**
   * Modifier le droit d'un utilisateur
   */

  updateEnabledUser(userPublicId: string): Observable<any> {
    return this.http.put<any>(
      `${this.apiUrl}/update-enabled/${userPublicId}`,
      {}
    );
  }

  /**
   * Supprimer un utilisateur
   */

  deleteUser(userId: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/${userId}`
    );
  }

}
