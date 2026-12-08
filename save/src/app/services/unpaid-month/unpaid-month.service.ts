import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from 'src/app/environments/environment';
import { Observable } from 'rxjs';
import { UserUnpaidMonthCount } from 'src/app/core/models/UserUnpaidMonthCount';
import { UnpaidMonth } from 'src/app/core/models/UnpaidMonth';
import { UnpaidMonthCount } from 'src/app/core/enum/UnpaidMonthCount';

@Injectable({
  providedIn: 'root'
})
export class UnpaidMonthService {

  private apiUrl = `${environment.apiUrl}/unpaid-months`;

    constructor(private http: HttpClient) { }

    /**
       * Créer un mois impayé
       */
      createUnpaidMonth(contract: UnpaidMonth): Observable<UnpaidMonth> {

        return this.http.post<UnpaidMonth>(
          `${this.apiUrl}`,
          contract
        );
      }

    /**
       * Modifier un mois impayé
       */
      updateUnpaidMonth(
        publicId: string,
        request: UnpaidMonth
      ): Observable<UnpaidMonth> {

        return this.http.put<UnpaidMonth>(
          `${this.apiUrl}/${publicId}`,
          request
        );
      }

    /*
    * Liste des mois impayés d'un utitilisateur
    */
    getUnpaidMonthsByUser(userPublicId: string): Observable<UnpaidMonth[]> {
      return this.http.get<UnpaidMonth[]>(
        `${this.apiUrl}/user/${userPublicId}`
      );
    }

    /*
    * Trouver un mois impayé par id
    */
    getUnpaidMonthById(publicId: string): Observable<UnpaidMonth> {
      return this.http.get<UnpaidMonth>(
        `${this.apiUrl}/${publicId}`
      );
    }

    /*
    * Trouver non rémunéré par mois
    */
    getUnpaidMonthsByContract(month: string): Observable<UnpaidMonth[]> {
      return this.http.get<UnpaidMonth[]>(
        `${this.apiUrl}/month/${month}`
      );
    }

    /**
       * Nombre de paiement de chaque user
       */
      getCountUnpaidMonthsByUser(): Observable<UserUnpaidMonthCount[]>{
        return this.http.get<UserUnpaidMonthCount[]>(
          `${this.apiUrl}/unpaid-by-user`
        );
      }

      countByMonth(): Observable<UnpaidMonthCount[]>{
        return this.http.get<UnpaidMonthCount[]>(
          `${this.apiUrl}/count-by-month`
        );
      }

      /**
       * Supprimer un paiement
       */
      deleteUnpaidMonth(
        publicId: string
      ): Observable<void> {

        return this.http.delete<void>(
          `${this.apiUrl}/${publicId}`
        );
      }
}
