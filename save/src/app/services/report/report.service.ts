import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from 'src/app/environments/environment';
import { Report } from 'src/app/core/models/Report';
import { UserReportCount } from 'src/app/core/models/UserReportCount';

@Injectable({
  providedIn: 'root'
})
export class ReportService {

  private apiUrl = `${environment.apiUrl}/reports`;

  constructor(private http: HttpClient) {}

  /**
   * Créer un rapport
   */
  createReport(report: Report): Observable<Report> {
    return this.http.post<Report>(
      this.apiUrl,
      report
    );
  }

  /**
   * Modifier un rapport
   */
  updateReport(
    publicId: string,
    report: Report
  ): Observable<Report> {

    return this.http.put<Report>(
      `${this.apiUrl}/${publicId}`,
      report
    );
  }

  /**
   * Récupérer un rapport par son publicId
   */
  getReportByPublicId(publicId: string): Observable<Report> {
    return this.http.get<Report>(
      `${this.apiUrl}/${publicId}`
    );
  }

  /**
   * Récupérer tous les rapports
   */
  getAllReports(): Observable<Report[]> {
    return this.http.get<Report[]>(
      this.apiUrl
    );
  }

  /**
   * Récupérer les rapports d'un utilisateur
   */
  getReportsByUser(userId: number): Observable<Report[]> {
    return this.http.get<Report[]>(
      `${this.apiUrl}/user/${userId}`
    );
  }

  /**
   * Récupérer les rapports par date
   */
  getReportsByDate(date: string): Observable<Report[]> {
    return this.http.get<Report[]>(
      `${this.apiUrl}/report-by-date/${date}`
    );
  }

  /**
   * Récupérer les rapports par date eyt user
   */
  getReportsByDateAndUser(date: string): Observable<Report[]> {
    return this.http.get<Report[]>(
      `${this.apiUrl}/report-by-date-user/${date}`
    );
  }

  /**
   * Récupérer le nombre de rapports par utilisateur
   */
  getReportGroupedByUser(): Observable<UserReportCount[]> {
    return this.http.get<UserReportCount[]>(
      `${this.apiUrl}/grouped-by-user`
    );
  }

  /**
   * Supprimer un rapport
   */
  delete(publicId: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/${publicId}`
    );
  }
}
