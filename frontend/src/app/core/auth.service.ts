import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, of, switchMap, tap } from 'rxjs';
import { API_URL } from './api';

export interface Profile {
  fullName: string;
  email: string;
  role: 'PARTICIPANT' | 'ORGANISER';
}

export interface RegisterResult {
  fullName: string;
  email: string;
  message: string;
}

interface LoginResponse {
  token: string;
  expiresInSeconds: number;
}

const TOKEN_KEY = 'cms_token';

/**
 * Keeps the login state. The token is kept in sessionStorage, so it is forgotten when the tab closes.
 * The page only hides buttons by role. The backend is what really enforces permissions.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly tokenSignal = signal<string | null>(sessionStorage.getItem(TOKEN_KEY));

  readonly profile = signal<Profile | null>(null);
  readonly isLoggedIn = computed(() => this.tokenSignal() !== null);
  readonly isOrganiser = computed(() => this.profile()?.role === 'ORGANISER');

  get token(): string | null {
    return this.tokenSignal();
  }

  register(fullName: string, email: string, password: string): Observable<RegisterResult> {
    return this.http.post<RegisterResult>(`${API_URL}/auth/register`, { fullName, email, password });
  }

  login(email: string, password: string): Observable<Profile> {
    return this.http.post<LoginResponse>(`${API_URL}/auth/login`, { email, password }).pipe(
      tap((res) => {
        sessionStorage.setItem(TOKEN_KEY, res.token);
        this.tokenSignal.set(res.token);
      }),
      switchMap(() => this.loadProfile()),
    );
  }

  /** Returns the profile, loading it from the server if needed. Returns null if not logged in. */
  ensureProfile(): Observable<Profile | null> {
    const current = this.profile();
    if (current) {
      return of(current);
    }
    if (!this.tokenSignal()) {
      return of(null);
    }
    return this.loadProfile().pipe(
      catchError(() => {
        this.clearSession();
        return of(null);
      }),
    );
  }

  /** Ends the session on the server first (BUG-01), then forgets the token in the browser. */
  logout(): void {
    const finish = () => {
      this.clearSession();
      this.router.navigate(['/login']);
    };
    if (!this.tokenSignal()) {
      finish();
      return;
    }
    this.http
      .post<void>(`${API_URL}/auth/logout`, {})
      .pipe(catchError(() => of(null)))
      .subscribe(finish);
  }

  clearSession(): void {
    sessionStorage.removeItem(TOKEN_KEY);
    this.tokenSignal.set(null);
    this.profile.set(null);
  }

  private loadProfile(): Observable<Profile> {
    return this.http.get<Profile>(`${API_URL}/users/me`).pipe(tap((p) => this.profile.set(p)));
  }
}
