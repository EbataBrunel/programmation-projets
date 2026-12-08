import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from 'src/app/environments/environment';
import { Card } from 'src/app/core/models/Card';
import { CustomerCount } from 'src/app/core/models/CustomerCount';
import { CardCountByYear } from 'src/app/core/models/CardCountByYear';
import { ClosedCount } from 'src/app/core/models/ClosedCount';
import { Recipe } from 'src/app/core/models/Recipe';
import { PassageDateRequest } from 'src/app/core/models/PassageDateRequest';
import { DailyWithdrawal } from 'src/app/core/models/DailyWithdrawal';
import { CustomerWithdrawal } from 'src/app/core/models/CustomerWithdrawal';
import { MonthlyCardStatistics } from 'src/app/core/models/MonthlyCardStatistics';
import { CardHistory } from 'src/app/core/models/CardHistory';

@Injectable({
  providedIn: 'root'
})
export class CardService {

  private readonly apiUrl = `${environment.apiUrl}/cards`;

  constructor(private http: HttpClient) { }

  getCards(): Observable<Card[]> {
    return this.http.get<Card[]>(this.apiUrl);
  }

  addCard(card: Card): Observable<Card> {
    return this.http.post<Card>(this.apiUrl, card);
  }

  getCountCardsByCustomer(): Observable<CustomerCount[]>{
    return this.http.get<CustomerCount[]>(`${this.apiUrl}/count/card`);
  }

  findCardsByCustomerIdPublic(customerId: number): Observable<Card[]>{
    return this.http.get<Card[]>(`${this.apiUrl}/public/customer/${customerId}`);
  }

  getCustomerCardsByStatus(
    customerId: number,
    isClosed: boolean
  ): Observable<Card[]> {

    return this.http.get<Card[]>(
      `${this.apiUrl}/public/customer-closed/${customerId}`,
      {
        params: {
          isClosed: isClosed
        }
      }
    );
  }

  findCardsByCustomerId(customerId: number): Observable<Card[]>{
    return this.http.get<Card[]>(
      `${this.apiUrl}/customer/${customerId}`
    );
  }

  getClosedNonWithdrawnCardsByCustomer(customerId: number): Observable<Card[]> {
    return this.http.get<Card[]>(
      `${this.apiUrl}/public/customer/closed-no-withdrawn/${customerId}`
    );
  }

  getTotalAmountCustomerClosedCards(customerId: number): Observable<number>{
    return this.http.get<number>(`${this.apiUrl}/public/customer-cards/closed/total/${customerId}`);
  }

  updateClosedCard(publicId: string): Observable<Card> {
      return this.http.patch<Card>(
        `${this.apiUrl}/update-closed/${publicId}`,{}
      );
  }

  updateClosedCardCustomer(publicId: string): Observable<Card> {
      return this.http.patch<Card>(
        `${this.apiUrl}/public/update-closed/${publicId}`,{}
      );
  }


  updateWithdrawnCard(publicId: string): Observable<Card> {
      return this.http.patch<Card>(
        `${this.apiUrl}/public/update-withdrawn/${publicId}`,{}
      );
  }

  updatePassageDate(
    request: PassageDateRequest
  ): Observable<Card[]> {

    return this.http.put<Card[]>(
      `${this.apiUrl}/public/passage-date`,
      request
    );
  }

  updateCard(card: Card): Observable<Card> {
      return this.http.patch<Card>(
        `${this.apiUrl}/${card.publicId}`,
        card
      );
  }

  deleteCard(publicId: string): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${publicId}`);
  }

  getCard(publicId: string): Observable<Card> {
    return this.http.get<Card>(`${this.apiUrl}/${publicId}`);
  }

  getCardById(id: number): Observable<Card> {
    return this.http.get<Card>(`${this.apiUrl}/id/${id}`);
  }

  getTotalAmount(): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/stat/amount-total`);
  }

  getTotalWithdrawn(): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/stat/withdrawn-total`);
  }

  getCardTotal(): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/stat/card-total`);
  }

  getCardsByYear(year: number): Observable<Card[]> {

      const params = new HttpParams()
        .set('year', year);

      return this.http.get<Card[]>(
        `${this.apiUrl}/year`,
        { params }
      );
  }

  getCardsByMonth(year: number, month: number): Observable<Card[]> {

      const params = new HttpParams()
        .set('year', year)
        .set('month', month);

      return this.http.get<Card[]>(
        `${this.apiUrl}/month`,
        { params }
      );
  }

  countCardsByYear(): Observable<CardCountByYear[]> {
      return this.http.get<CardCountByYear[]>(
        `${this.apiUrl}/statistics/by-year`
      );
  }

  /* Grouper les cartes par le statut de clôture */
  getCountCardsByClosed(): Observable<ClosedCount[]> {
      return this.http.get<ClosedCount[]>(
        `${this.apiUrl}/count-by-closed`
      );
  }

  /* Grouper les cartes par le statut de fin */
  getCountCardsByFinished(): Observable<ClosedCount[]> {
      return this.http.get<ClosedCount[]>(
        `${this.apiUrl}/count-by-finished`
      );
  }

  /* Total de montants des cartes en cours*/
  getAmountTotalCardClosed(): Observable<number>{
    return this.http.get<number>(
        `${this.apiUrl}/total-amount-closed`
      );
  }

  getTotalAmountToWithdrawCustomer(customerId: number): Observable<number> {
    return this.http.get<number>(
      `${this.apiUrl}/public/total-to-withdraw/${customerId}`
    );
  }

  getDailyWithdrawals(): Observable<DailyWithdrawal[]> {
    return this.http.get<DailyWithdrawal[]>(
      `${this.apiUrl}/daily-withdrawals`
    );
  }

  getWithdrawalsByDate(date: string): Observable<CustomerWithdrawal[]> {

    return this.http.get<CustomerWithdrawal[]>(
      `${this.apiUrl}/withdrawals-by-date`,
      {
        params: { date }
      }
    );
  }

  getRecipeByClosed(): Observable<Recipe>{
    return this.http.get<Recipe>(
        `${this.apiUrl}/recipe-by-closed`
    );
  }

  getCardsByAgencySchedule( schedulePublicId: string ): Observable<Card[]> {
    return this.http.get<Card[]>(
      `${this.apiUrl}/agency-schedule/${schedulePublicId}`
    );
  }

  getTotalPassageDate( schedulePublicId: string ): Observable<number> {
    return this.http.get<number>( `${this.apiUrl}/agency-schedule/total/${schedulePublicId}` );
  }

  getMonthlyStatistics(year: number): Observable<MonthlyCardStatistics[]> {
    return this.http.get<MonthlyCardStatistics[]>(
      `${this.apiUrl}/monthly-statistics/${year}`
    );
  }

  getCardHistory(cardId: number): Observable<CardHistory[]> {
    return this.http.get<CardHistory[]>(
      `${this.apiUrl}/${cardId}/history`
    );
  }

  getAllCardHistory(): Observable<CardHistory[]> {
    return this.http.get<CardHistory[]>(
      `${this.apiUrl}/history`
    );
  }
}
