import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from 'src/app/environments/environment';

import { SalaryPayment } from 'src/app/core/models/SalaryPayment';
import { UserPaymentCount } from 'src/app/core/models/UserPaymentCount';
import { PaymentCountByYear } from 'src/app/core/models/PaymentCountByYear';
import { SalaryPaymentStatus } from 'src/app/core/enum/SalaryPaymentStatus';

@Injectable({
  providedIn: 'root'
})
export class SalaryPaymentService {

  private apiUrl = `${environment.apiUrl}/salary-payments`;

  constructor(private http: HttpClient) {}


  /**
   * Créer un paiement
   */
  create(salary: SalaryPayment): Observable<SalaryPayment> {

    return this.http.post<SalaryPayment>(
      `${this.apiUrl}`,
      salary
    );
  }

  /**
   * Modifier un paiement
   */
  update(
    publicId: string,
    request: SalaryPayment
  ): Observable<SalaryPayment> {

    return this.http.put<SalaryPayment>(
      `${this.apiUrl}/${publicId}`,
      request
    );
  }

  /**
   * Récupérer un paiement
   */
  findByPublicId(
    publicId: string
  ): Observable<SalaryPayment> {

    return this.http.get<SalaryPayment>(
      `${this.apiUrl}/${publicId}`
    );
  }

  /**
   * Récupérer tous les paiements
   */
  findAll(): Observable<SalaryPayment[]> {

    return this.http.get<SalaryPayment[]>(
      this.apiUrl
    );
  }

  /**
   * Récupérer les paiements d'un utilisateur
   */
  findByUser(
    userId: number
  ): Observable<SalaryPayment[]> {

    return this.http.get<SalaryPayment[]>(
      `${this.apiUrl}/user/${userId}`
    );
  }

  /**
   * Récupérer les paiements d'un utilisateur
   */
  findPaymentsByUser(): Observable<SalaryPayment[]> {

    return this.http.get<SalaryPayment[]>(
      `${this.apiUrl}/user`
    );
  }

   /**
   * Récupérer les paiements d'une année
   */
  findAllByYear(year: number): Observable<SalaryPayment[]> {
    return this.http.get<SalaryPayment[]>(
      `${this.apiUrl}/year/${year}`
    );
  }

  /**
   * Récupérer les paiements d'un mois
   */
  findByMonth(year: number, month: number): Observable<SalaryPayment[]> {
    const params = new HttpParams()
            .set('year', year)
            .set('month', month);
    return this.http.get<SalaryPayment[]>(
      `${this.apiUrl}/month`,
      {params}
    );
  }

  /**
   * Nombre de paiement de chaque user
   */
  getCountPaymentsByUser(): Observable<UserPaymentCount[]>{
    return this.http.get<UserPaymentCount[]>(
      `${this.apiUrl}/payments-by-user`
    );
  }

  /**
   * Récuperer les paiements d'un statut
   */
  getPaymentsByStatus(status: SalaryPaymentStatus): Observable<SalaryPayment[]> {
    return this.http.get<SalaryPayment[]>(
      `${this.apiUrl}/status/${status}`
    );
  }

  /**
   * Nombre de paiement par an
   */
  countPaymentsByYear(): Observable<PaymentCountByYear[]> {
    return this.http.get<PaymentCountByYear[]>(
      `${this.apiUrl}/payments-by-year`
    );
  }

  /**
  *  Somme de tous les netAmount
  */
  sumAllNetAmount(): Observable<number> {
    return this.http.get<number>(
      `${this.apiUrl}/total-net`
    );
  }

  /**
  *  Somme des netAmount pour une année
  */
  sumNetAmountByYear(year: number): Observable<number> {
    return this.http.get<number>(
      `${this.apiUrl}/total-net/year/${year}`
    );
  }

  /**
  * Somme des netAmount pour un mois d'une année
  */
  sumNetAmountByMonth(
      year: number,
      month: number
  ): Observable<number> {

      const params = new HttpParams()
            .set('year', year)
            .set('month', month);

      return this.http.get<number>(
        `${this.apiUrl}/total-net/month`,
        { params }
      );
  }

  /**
  * Mise à jour du statut de paiement
  */
    updateStatus(
      publicId: string,
      status: SalaryPaymentStatus
    ): Observable<SalaryPayment> {

      const params = new HttpParams()
            .set('publicId', publicId)
            .set('status', status);

      return this.http.patch<SalaryPayment>(
        `${this.apiUrl}/status`,
        {},
        { params }
      );
    }

  /**
     * Retourne le nombre de paiements PENDING d'un utilisateur.
    */
  countPendingPaymentsUser(userId: number): Observable<number> {
    return this.http.get<number>(
      `${this.apiUrl}/user/${userId}/pending/count`
    );
  }

  /**
     * Retourne le nombre de paiements PENDING.
    */
  countPendingPayments(): Observable<number> {
    return this.http.get<number>(
      `${this.apiUrl}/user/pending/count`
    );
  }

  downloadPdfSalary(paymentPublicId: string): Observable<Blob> {

      return this.http.get(`${this.apiUrl}/exports/pdf/${paymentPublicId}`, {responseType: 'blob'}
      );

  }

  /**
   * Supprimer un paiement
   */
  delete(
    publicId: string
  ): Observable<void> {

    return this.http.delete<void>(
      `${this.apiUrl}/${publicId}`
    );
  }
}
