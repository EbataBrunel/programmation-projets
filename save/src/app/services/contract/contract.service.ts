import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Contract } from 'src/app/core/models/Contract';
import { environment } from 'src/app/environments/environment';
import { UserContractCount } from 'src/app/core/models/UserContractCount';
import { ContractType } from 'src/app/core/enum/ContractType';
import { User } from 'src/app/core/models/User';

@Injectable({
  providedIn: 'root'
})
export class ContractService {

  private apiUrl = `${environment.apiUrl}/contracts`;

  constructor(private http: HttpClient) { }

  /**
     * Créer un contrat
     */
    createContract(contract: Contract): Observable<Contract> {

      return this.http.post<Contract>(
        `${this.apiUrl}`,
        contract
      );
    }

  /**
     * Modifier un paiement
     */
    updateContract(
      publicId: string,
      request: Contract
    ): Observable<Contract> {

      return this.http.put<Contract>(
        `${this.apiUrl}/${publicId}`,
        request
      );
    }

  /*
  * Liste d'un contrats d'un utitilisateur
  */
  getContractsByUser(userPublicId: string): Observable<Contract[]> {
    return this.http.get<Contract[]>(
      `${this.apiUrl}/user/${userPublicId}`
    );
  }

  /*
  * Trouver un contrat par id
  */
  getContractById(publicId: string): Observable<Contract> {
    return this.http.get<Contract>(
      `${this.apiUrl}/${publicId}`
    );
  }

  /*
  * Trouver les mois d'un contrat
  */
  getContractsMonths(publicId: string): Observable<string[]> {
    return this.http.get<string[]>(
      `${this.apiUrl}/${publicId}/months`
    );
  }

  /**
     * Nombre de paiement de chaque user
     */
    getCountContractsByUser(): Observable<UserContractCount[]>{
      return this.http.get<UserContractCount[]>(
        `${this.apiUrl}/contracts-by-user`
      );
    }


    getContractsByContractType(contractType: ContractType): Observable<Contract[]> {
    return this.http.get<Contract[]>(
      `${this.apiUrl}/type/${contractType}`
    );
  }


    downloadPdfContract(contractPublicId: string): Observable<Blob> {

        return this.http.get(`${this.apiUrl}/contract-pdf/${contractPublicId}`, {responseType: 'blob'}
        );

    }

    getContractByUserAndMonth(userId: number, month: string): Observable<Contract> {

      const params = new HttpParams()
              .set('userId', userId)
              .set('month', month);

      return this.http.get<Contract>(
              `${this.apiUrl}/user/month`,
              { params }
      );
    }

    /*
    * Vérifier si un utilisateur possède un contrat en cours
    */
    hasActiveContract(userId: number): Observable<boolean> {
      return this.http.get<boolean>(
        `${this.apiUrl}/user/active/${userId}`
      );
    }

    /*
    * Récupérer tous les utilisateurs ayant un contrat en cours
    */
    getUsersWithActiveContract(): Observable<User[]> {
      return this.http.get<User[]>(
        `${this.apiUrl}/users/active`
      );
    }

    /**
     * Supprimer un paiement
     */
    deleteContract(
      publicId: string
    ): Observable<void> {

      return this.http.delete<void>(
        `${this.apiUrl}/${publicId}`
      );
    }
}
