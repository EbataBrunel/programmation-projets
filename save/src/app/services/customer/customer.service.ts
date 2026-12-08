import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable } from 'rxjs';
import { environment } from 'src/app/environments/environment';
import { Customer } from 'src/app/core/models/Customer';
import { LoginRequest } from 'src/app/core/models/LoginRequest';
import { ChangePasswordRequest } from 'src/app/core/models/ChangePasswordRequest';
import { PasswordRequest } from 'src/app/core/models/PasswordRequest';
import { CustomerAdvise } from 'src/app/core/models/CustomerAdvise';
import { GenderCount } from 'src/app/core/models/GenderCount';

@Injectable({
  providedIn: 'root'
})
export class CustomerService {
  private readonly apiUrl = `${environment.apiUrl}/customers`;

  private customerSubject = new BehaviorSubject<Customer | null>(null); // Stocke une valeur qui sera dispobnible à tous les abonnés

  customer$ = this.customerSubject.asObservable(); // notifier automatiquement tous les composants abonnés quand la valeur change

  constructor(private http: HttpClient) { }

  setCustomer(customer: Customer | null): void {
    this.customerSubject.next(customer);
  }

  getCustomers(): Observable<Customer[]> {
    return this.http.get<Customer[]>(this.apiUrl);
  }

  addCustomer(formData: FormData): Observable<Customer> {
    return this.http.post<Customer>(`${this.apiUrl}`, formData);
  }

  updateCustomer(publicId: string, formData: FormData): Observable<Customer> {
    return this.http.patch<Customer>(
      `${this.apiUrl}/${publicId}`,
      formData
    );
  }

  deleteCustomer(publicId: string): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${publicId}`);
  }

  getCustomer(publicId: string): Observable<Customer> {
    return this.http.get<Customer>(`${this.apiUrl}/${publicId}`);
  }

  getCustomerByPhone(phone: string): Observable<Customer> {
    return this.http.get<Customer>(
      `${this.apiUrl}/by-phone/${phone}`
    );
  }

  getCustomersByAdvisor(): Observable<Customer[]> {
    return this.http.get<Customer[]>(
      `${this.apiUrl}/advisor`
    );
  }

  customerLogin(request: LoginRequest): Observable<Customer> {
    return this.http.post<Customer>(
      `${this.apiUrl}/customer-login`,
      request
    );
  }

  resetPassword(publicId: string): Observable<void> {
    return this.http.get<void>(
      `${this.apiUrl}/reset-password/${publicId}`
    );
  }

  changePassword(publicId: string, request: ChangePasswordRequest){
    return this.http.patch(`${this.apiUrl}/change-password/${publicId}`, request);
  }

  existsPassword(request: PasswordRequest, customerPublicId: string): Observable<boolean> {
      return this.http.post<boolean>(`${this.apiUrl}/exists-password/${customerPublicId}`, request);
  }

  customerLogout() {
    localStorage.removeItem('phone');
    //localStorage.removeItem('roles');
    this.customerSubject.next(null);
  }

  getPhone(): string | null {
    return localStorage.getItem('phone');
  }

  isCustomerAuthenticated(): boolean {
    return !!this.getPhone();
  }

  /**
   * Modifier le droit d'un utilisateur
   */

  updateEnabledCustomer(customerPublicId: string): Observable<any> {
    return this.http.put<any>(
      `${this.apiUrl}/update-enabled/${customerPublicId}`,
      {}
    );
  }

  /**
   * Changer le conseiller de du clent
   */

  updateCustomerAdvisor(customerAdvise: CustomerAdvise,  customerPublicId: string): Observable<Customer> {
    return this.http.put<Customer>(
      `${this.apiUrl}/update-advise/${customerPublicId}`,
      customerAdvise
    );
  }

  /**
   * Restaure le client après
   * un refresh de la page
   */
  restoreCurrentCustomer(): void {

    const phone = this.getPhone();

    // Aucun client enregistré
    if (!phone) {
      this.customerSubject.next(null);
      return;
    }

    // Récupération du client depuis le backend
    this.getCustomerByPhone(phone).subscribe({
      next: (customer: Customer) => {

        console.log('Client restauré :', customer);

        this.customerSubject.next(customer);
      },

      error: (error) => {

        console.error(
          'Impossible de restaurer le client :',
          error
        );

        // Le client n'existe plus ou session invalide
        this.customerSubject.next(null);

        localStorage.removeItem('phone');
      }
    });
  }

  countCustomersByGender() {
    return this.http.get<GenderCount[]>(
      `${this.apiUrl}/count-by-gender`
    );
  }

}
