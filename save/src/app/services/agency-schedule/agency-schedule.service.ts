import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from 'src/app/environments/environment';
import { AgencySchedule } from 'src/app/core/models/AgencySchedule';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AgencyScheduleService {

private readonly apiUrl = `${environment.apiUrl}/agency-schedules`;

  constructor(private http: HttpClient) { }

  getAgencySchedules(): Observable<AgencySchedule[]> {
    return this.http.get<AgencySchedule[]>(this.apiUrl);
  }

  getSchedulesFromTomorrow(): Observable<AgencySchedule[]> {
    return this.http.get<AgencySchedule[]>(
      `${this.apiUrl}/public/from-tomorrow`
    );
  }

  getAgencySchedule(publicId: string): Observable<AgencySchedule> {
      return this.http.get<AgencySchedule>(`${this.apiUrl}/${publicId}`);
    }

  addAgencySchedule(agencySchedule: AgencySchedule): Observable<AgencySchedule> {
    return this.http.post<AgencySchedule>(`${this.apiUrl}`, agencySchedule);
  }

  updateAgencySchedule(publicId: string, agenceSchedule: AgencySchedule): Observable<AgencySchedule> {
    return this.http.put<AgencySchedule>(
      `${this.apiUrl}/${publicId}`,
      agenceSchedule
    );
  }

  deleteAgencySchedule(publicId: string): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${publicId}`);
  }

}
