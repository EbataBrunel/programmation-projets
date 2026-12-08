import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { CashBoxNature } from 'src/app/core/enum/CashBoxNature';
import { CashBoxType } from 'src/app/core/enum/CashBoxType';
import { CashBox } from 'src/app/core/models/CashBox';
import { CashBoxHistory } from 'src/app/core/models/CashBoxHistory';
import { CashBoxNatureCount } from 'src/app/core/models/CashBoxNatureCount';
import { CashBoxTypeCount } from 'src/app/core/models/CashBoxTypeCount';
import { RecipeCashBox } from 'src/app/core/models/RecipeCashBox';
import { environment } from 'src/app/environments/environment';

@Injectable({
  providedIn: 'root'
})
export class CashBoxService {

  private readonly apiUrl = `${environment.apiUrl}/cash-boxes`;

    constructor(private http: HttpClient) { }

    getCashBoxes(): Observable<CashBox[]> {
      return this.http.get<CashBox[]>(this.apiUrl);
    }

    addCashBox(cashbox: CashBox): Observable<CashBox> {
      return this.http.post<CashBox>(`${this.apiUrl}`, cashbox);
    }

    updateCashBox(publicId: string, cashbox: CashBox): Observable<CashBox> {
      return this.http.patch<CashBox>(
        `${this.apiUrl}/${publicId}`,
        cashbox
      );
    }

    deleteCashBox(publicId: string): Observable<any> {
      return this.http.delete(`${this.apiUrl}/${publicId}`);
    }

    getCashBox(publicId: string): Observable<CashBox> {
      return this.http.get<CashBox>(`${this.apiUrl}/${publicId}`);
    }

    getCashBoxTypeTotal(cashboxType: CashBoxType): Observable<number>{
      return this.http.get<number>(`${this.apiUrl}/box-type-total/${cashboxType}`);
    }

    /*
    getCashBoxNatureTotal(cashboxNature: CashBoxNature): Observable<number>{
      return this.http.get<number>(`${this.apiUrl}/box-nature-total/${cashboxNature}`);
    }


    getCashBoxTypeOtherTotal(cashboxType: CashBoxType): Observable<number>{
      return this.http.get<number>(`${this.apiUrl}/box-type-other-total/${cashboxType}`);
    }


    getCashBoxTotal(): Observable<number>{
      return this.http.get<number>(`${this.apiUrl}/cash-box-total`);
    }*/

    getRecipeCashBox(): Observable<RecipeCashBox>{
      return this.http.get<RecipeCashBox>(`${this.apiUrl}/recipe-cash`);
    }

    getRegisterNetTotal(): Observable<number>{
      return this.http.get<number>(`${this.apiUrl}/register-net-total`);
    }

    getBankTotal(): Observable<number>{
      return this.http.get<number>(`${this.apiUrl}/bank-total`);
    }

    getCashBoxesByNature(cashboxNature: CashBoxNature): Observable<CashBox[]>{
      return this.http.get<CashBox[]>(`${this.apiUrl}/cash-by-nature/${cashboxNature}`);
    }

    getCountCashBoxType(): Observable<CashBoxTypeCount[]>{
      return this.http.get<CashBoxTypeCount[]>(`${this.apiUrl}/count-type`);
    }

    getCountCashBoxNature(cashboxType: CashBoxType): Observable<CashBoxNatureCount[]>{
      return this.http.get<CashBoxNatureCount[]>(`${this.apiUrl}/count-nature/${cashboxType}`);
    }


    getHistory(publicId: string) {
      return this.http.get<CashBoxHistory[]>(
        `${this.apiUrl}/${publicId}/history`
      );
    }

    getAllHistory(): Observable<CashBoxHistory[]> {
      return this.http.get<CashBoxHistory[]>(
        `${this.apiUrl}/history`
      );
    }

}
