import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from './api';

export interface Conference {
  id: string;
  code: string;
  title: string;
  description: string | null;
  venue: string;
  startDate: string; // YYYY-MM-DD
  registrationOpen: boolean;
  createdBy: string;
  createdAt: string;
  updatedAt: string;
}

export interface CreateConference {
  code: string;
  title: string;
  description: string;
  venue: string;
  startDate: string | null;
}

export interface UpdateConference {
  title: string;
  description: string;
  venue: string;
  startDate: string | null;
  registrationOpen: boolean;
}

export interface ActionResponse {
  message: string;
  conference: Conference;
}

@Injectable({ providedIn: 'root' })
export class ConferenceService {
  private readonly http = inject(HttpClient);

  list(): Observable<Conference[]> {
    return this.http.get<Conference[]>(`${API_URL}/conferences`);
  }

  get(id: string): Observable<Conference> {
    return this.http.get<Conference>(`${API_URL}/conferences/${id}`);
  }

  create(body: CreateConference): Observable<ActionResponse> {
    return this.http.post<ActionResponse>(`${API_URL}/conferences`, body);
  }

  update(id: string, body: UpdateConference): Observable<ActionResponse> {
    return this.http.put<ActionResponse>(`${API_URL}/conferences/${id}`, body);
  }
}
