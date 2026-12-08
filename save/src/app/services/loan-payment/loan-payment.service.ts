import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from 'src/app/environments/environment';
import { LoanPayment } from 'src/app/core/models/LoanPayment';
import { LoanPaymentCount } from 'src/app/core/models/LoanPaymentCount';
import { LoanPaymentHistory } from 'src/app/core/models/LoanPaymentHistory';


@Injectable({
  providedIn: 'root'
})
export class LoanPaymentService {

  private apiUrl = `${environment.apiUrl}/loan-payments`;

  constructor(
    private http: HttpClient
  ) {}

  /**
   * Créer une demande de remboursement mensuel.
   */
  createLoanPayment(loanPayment: LoanPayment): Observable<LoanPayment> {

    return this.http.post<LoanPayment>(
      this.apiUrl,
      loanPayment
    );
  }

  /**
   * Récupérer un remboursement par son publicId.
   */
  findByPublicId( publicId: string): Observable<LoanPayment> {

    return this.http.get<LoanPayment>(
      `${this.apiUrl}/${publicId}`
    );
  }

  /**
   * Récupérer tous les remboursements
   * d'un LoanRequest.
   */
  findByLoanRequestCustomer(
    loanRequestId: number
  ): Observable<LoanPayment[]> {

    return this.http.get<LoanPayment[]>(
      `${this.apiUrl}/public/loan/${loanRequestId}`
    );
  }


  /**
   * Récupérer tous les remboursements
   * d'un LoanRequest.
   */
  findByLoanRequest(
    loanRequestId: number
  ): Observable<LoanPayment[]> {

    return this.http.get<LoanPayment[]>(
      `${this.apiUrl}/loan/${loanRequestId}`
    );
  }

  /**
   * Traiter un remboursement.
   */
  process(
    publicId: string,
    adminId: number
  ): Observable<LoanPayment> {

    return this.http.patch<LoanPayment>(
      `${this.apiUrl}/${publicId}/process`,
      null,
      {
        params: {
          adminId: adminId.toString()
        }
      }
    );
  }

  /**
   * Compter les remboursements par LoanRequest.
   */
  countByLoanRequest(): Observable<LoanPaymentCount[]> {

    return this.http.get<LoanPaymentCount[]>(
      `${this.apiUrl}/count-by-loan`
    );
  }

  /**
   * Modifier une demande de remboursement mensuel.
   */
  updateLoanPayment(loanPayment: LoanPayment, publicId: string): Observable<LoanPayment> {

    return this.http.put<LoanPayment>(
      `${this.apiUrl}/${publicId}`,
      loanPayment
    );
  }

  /**
   * Supprimer un paiement.
   */
  deleteLoanPayment(publicId: string): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${publicId}`);
  }

  /**
   * Historique de remboursement.
   */
  getHistory(publicId: string) {
    return this.http.get<LoanPaymentHistory[]>(
      `${this.apiUrl}/${publicId}/history`
    );
  }

  /**
   * Historique de tous remboursements.
   */
  getAllHistory() {
    return this.http.get<LoanPaymentHistory[]>(
      `${this.apiUrl}/history`
    );
  }
}
