import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from './api';

export interface Registration {
  id: string;
  conferenceId: string;
  conferenceCode: string;
  conferenceTitle: string;
  venue: string;
  startDate: string;
  registeredAt: string;
}

export interface RegistrationResult {
  message: string;
  registration: Registration;
}

@Injectable({ providedIn: 'root' })
export class RegistrationService {
  private readonly http = inject(HttpClient);

  register(conferenceId: string): Observable<RegistrationResult> {
    return this.http.post<RegistrationResult>(`${API_URL}/conferences/${conferenceId}/registrations`, {});
  }

  mine(): Observable<Registration[]> {
    return this.http.get<Registration[]>(`${API_URL}/registrations/me`);
  }
}
