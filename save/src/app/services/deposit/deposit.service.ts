import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from 'src/app/environments/environment';
import { Deposit } from 'src/app/core/models/Deposit';
import { DepositsByCardCount } from 'src/app/core/models/DepositsByCardCount';
import { CustomerDepositsCount } from 'src/app/core/models/CustomerDepositsCount';
import { DepositCountByCustomer } from 'src/app/core/models/DepositCountByCustomer';
import { Card } from 'src/app/core/models/Card';
import { TableDeposit } from 'src/app/core/models/TableDeposit';
import { DepositHistory } from 'src/app/core/models/DepositHistory';

@Injectable({
  providedIn: 'root'
})
export class DepositService {

  private readonly apiUrl = `${environment.apiUrl}/deposits`;

    constructor(private http: HttpClient) { }

    getDeposits(): Observable<Deposit[]> {
      return this.http.get<Deposit[]>(this.apiUrl);
    }

    addDeposit(formData: FormData): Observable<Deposit> {
      return this.http.post<Deposit>(this.apiUrl, formData);
    }

    updateDeposit(publicId: string, formData: FormData): Observable<Deposit> {
      return this.http.patch<Deposit>(
        `${this.apiUrl}/${publicId}`,
        formData
      );
    }

    deleteDeposit(publicId: string): Observable<any> {
      return this.http.delete(`${this.apiUrl}/${publicId}`);
    }

    getDeposit(publicId: string): Observable<Deposit> {
      return this.http.get<Deposit>(`${this.apiUrl}/${publicId}`);
    }

    getDepositByCard(publicId: string): Observable<Deposit[]> {
        return this.http.get<Deposit[]>(`${this.apiUrl}/card/${publicId}`);
    }

    getCountCardByCustomerWithDeposit(): Observable<CustomerDepositsCount[]>{
      return this.http.get<CustomerDepositsCount[]>(`${this.apiUrl}/customers/deposit-count`);
    }

    getCountDepositsByCardAndCustomer(customerPublicId: string): Observable<DepositsByCardCount[]>{
      return this.http.get<DepositsByCardCount[]>(`${this.apiUrl}/count-deposits-by-card/${customerPublicId}`);
    }

    getCountDepositsByCustomer(): Observable<DepositCountByCustomer[]>{
      return this.http.get<DepositCountByCustomer[]>(`${this.apiUrl}/count-deposits-by-customer`);
    }

    getTableDeposit(card: Card): Observable<TableDeposit[]>{
      return this.http.get<TableDeposit[]>(`${this.apiUrl}/public/table/${card.publicId}`);
    }

    downloadPdf(cardPublicId: string): Observable<Blob> {

      return this.http.get(`${this.apiUrl}/exports/pdf/${cardPublicId}`, {responseType: 'blob'}
      );

    }

    getHistory(publicId: string) {
      return this.http.get<DepositHistory[]>(
        `${this.apiUrl}/${publicId}/history`
      );
    }

    getAllHistory() {
      return this.http.get<DepositHistory[]>(
        `${this.apiUrl}/history`
      );
    }
}
