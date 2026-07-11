import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, map, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthResponse } from '../models/auth.model';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly accessTokenSignal = signal<string | null>(null);
  private readonly refreshTokenSignal = signal<string | null>(null);
  private readonly currentUserSignal = signal<{ username: string; roles: string[] } | null>(null);

  readonly isAuthenticated = computed(() => this.accessTokenSignal() !== null);
  readonly currentUser = computed(() => this.currentUserSignal());

  login(username: string, password: string): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${environment.apiBaseUrl}/auth/login`, { username, password })
      .pipe(tap((response) => this.setSession(response)));
  }

  refreshToken(): Observable<AuthResponse> {
    const refreshToken = this.refreshTokenSignal();
    if (!refreshToken) {
      throw new Error('No refresh token available');
    }
    return this.http
      .post<AuthResponse>(`${environment.apiBaseUrl}/auth/refresh`, { refreshToken })
      .pipe(tap((response) => this.setSession(response)));
  }

  logout(): Observable<void> {
    const refreshToken = this.refreshTokenSignal();
    return this.http
      .post<void>(`${environment.apiBaseUrl}/auth/logout`, { refreshToken: refreshToken ?? '' })
      .pipe(tap(() => this.clearSession()));
  }

  clearSession(): void {
    this.accessTokenSignal.set(null);
    this.refreshTokenSignal.set(null);
    this.currentUserSignal.set(null);
  }

  getAccessToken(): string | null {
    return this.accessTokenSignal();
  }

  private setSession(response: AuthResponse): void {
    this.accessTokenSignal.set(response.accessToken);
    this.refreshTokenSignal.set(response.refreshToken);
    this.currentUserSignal.set({ username: response.username, roles: response.roles });
  }
}
