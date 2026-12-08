import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import { LoanRequest } from 'src/app/core/models/LoanRequest';
import { LoanRequestProcess } from 'src/app/core/models/LoanRequestProcess';
import { LoanRequestStatus } from 'src/app/core/enum/LoanRequestStatus';
import { environment } from 'src/app/environments/environment';
import { CustomerLoanRequestCount } from 'src/app/core/models/CustomerLoanRequestCount';
import { LoanRequestStatistics } from 'src/app/core/models/LoanRequestStatistics';
import { LoanRequestYearCount } from 'src/app/core/models/LoanRequestYearCount';

@Injectable({
  providedIn: 'root'
})
export class LoanRequestService {

  private apiUrl = `${environment.apiUrl}/loan-requests`;

  constructor(
    private http: HttpClient
  ) {}

  /**
   * Client crée une demande de prêt
   */
  create(
    dto: LoanRequest
  ): Observable<LoanRequest> {

    return this.http.post<LoanRequest>(
      `${this.apiUrl}/public`,
      dto
    );
  }

  /**
   * Toutes les demandes
   */
  getAll(): Observable<LoanRequest[]> {

    return this.http.get<LoanRequest[]>(
      this.apiUrl
    );
  }

  /**
   * Nombre de demande par clients
   */
  getCountLoanRequestByUser(): Observable<CustomerLoanRequestCount[]> {

    return this.http.get<CustomerLoanRequestCount[]>(
      `${this.apiUrl}/count-loans-customer`
    );
  }

  /**
   * Demande par publicId
   */
  getById(
    id: number
  ): Observable<LoanRequest> {

    return this.http.get<LoanRequest>(
      `${this.apiUrl}/id/${id}`
    );
  }

  /**
   * Demande par publicId
   */
  getByPublicId(
    publicId: string
  ): Observable<LoanRequest> {

    return this.http.get<LoanRequest>(
      `${this.apiUrl}/${publicId}`
    );
  }

  /**
   * Demandes d'un client
   */
  getByCustomer(
    customerId: number
  ): Observable<LoanRequest[]> {

    return this.http.get<LoanRequest[]>(
      `${this.apiUrl}/public/customer/${customerId}`
    );
  }

  /**
   * Demandes par statut
   */
  getByStatus(
    status: LoanRequestStatus
  ): Observable<LoanRequest[]> {

    return this.http.get<LoanRequest[]>(
      `${this.apiUrl}/status/${status}`
    );
  }

  /**
   * Demandes par statut
   */
  countByCustomerAndStatus(
    userId: number
  ): Observable<number> {
    const params = new HttpParams()
      .set('userId', userId)

    return this.http.get<number>(
      `${this.apiUrl}/customer/status`,
      { params }
    );
  }

  /**
   * Modifier le statut d'une demande.
   */
  processLoanRequestStatus(
    status: LoanRequestStatus,
    publicId: string
  ): Observable<void> {

    const params = new HttpParams()
      .set('status', status)
      .set('publicId', publicId);

    return this.http.get<void>(
      `${this.apiUrl}/status-request`,
      { params }
    );
  }

  /**
   * Client annule sa demande.
   */
  cancelLoanRequestStatus(
    publicId: string
  ): Observable<void> {

    return this.http.get<void>(
      `${this.apiUrl}/public/cancel-request/${publicId}`
    );
  }

  /**
   * Admin traite complètement une demande.
   */
  process(
    publicId: string,
    dto: LoanRequestProcess
  ): Observable<LoanRequest> {

    return this.http.put<LoanRequest>(
      `${this.apiUrl}/${publicId}/process`,
      dto
    );
  }

  /**
   * Supprimer une demande.
   */
  deleteLoanRequest(publicId: string): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${publicId}`);
  }

/**
 * Retourne les mois situés entre la date de début
 * et la date de fin du prêt.
 */
getLoanRequestMonths(
  id: number
): Observable<string[]> {

  return this.http.get<string[]>(
    `${this.apiUrl}/months/${id}`
  );
}


/**
 * Retourne toutes les demandes de prêt acceptées.
 */
getAcceptedLoanRequests(): Observable<LoanRequest[]> {

  return this.http.get<LoanRequest[]>(
    `${this.apiUrl}/accepted`
  );
}


  /**
 * Demande par status et année.
 */
  getByStatusAndYear(
    status: LoanRequestStatus,
    year: number
  ): Observable<LoanRequest[]> {

    const params = new HttpParams()
      .set('status', status)
      .set('year', year.toString());

    return this.http.get<LoanRequest[]>(
      `${this.apiUrl}/status/year`,
      { params }
    );
  }

  canCustomerRequestLoan(
    customerId: number
  ): Observable<boolean> {

    return this.http.get<boolean>(
      `${this.apiUrl}/public/can-request/${customerId}`
    );
  }

  countCustomerRequestLoanStatus(
    customerId: number
  ): Observable<number> {

    return this.http.get<number>(
      `${this.apiUrl}/public/count-request/${customerId}`
    );
  }

  /**
   * Statistiques.
   */
  getStatistics(): Observable<LoanRequestStatistics> {
    return this.http.get<LoanRequestStatistics>(
      `${this.apiUrl}/statistics`
    );
  }

  /**
   * Demande de prêt par année.
   */
  countLoanRequestByYear(): Observable<LoanRequestYearCount[]> {

    return this.http.get<LoanRequestYearCount[]>(
      `${this.apiUrl}/statistics/by-year`
    );
  }

  downloadPdfLoanRequestCustomer(loanRequestPublicId: string): Observable<Blob> {

      return this.http.get(`${this.apiUrl}/public/loan-request-pdf/${loanRequestPublicId}`, {responseType: 'blob'}
      );

  }

  downloadPdfLoanRequest(loanRequestPublicId: string): Observable<Blob> {

      return this.http.get(`${this.apiUrl}/loan-request-pdf/${loanRequestPublicId}`, {responseType: 'blob'}
      );

  }
}
