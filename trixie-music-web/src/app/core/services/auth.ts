import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { JSendResponse } from '../models/common.model';
import { LoginRequest, UserProfile } from '../models/auth.model';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly api = environment.apiUrl;

  currentUser = signal<UserProfile | null>(null);
  isLoggedIn = computed(() => this.currentUser() !== null);
  isAdmin = computed(() => this.currentUser()?.roles?.includes('ROLE_ADMIN') ?? false);

  constructor() {
    this.loadCurrentUser().subscribe({
      error: () => this.currentUser.set(null)
    });
  }

  login(credentials: LoginRequest): Observable<JSendResponse<string>> {
    return this.http.post<JSendResponse<string>>(`${this.api}/auth/login`, credentials).pipe(
      tap(res => {
        if (res.status === 'success') {
          this.loadCurrentUser().subscribe();
        }
      })
    );
  }

  loadCurrentUser(): Observable<JSendResponse<UserProfile>> {
    return this.http.get<JSendResponse<UserProfile>>(`${this.api}/users/me`).pipe(
      tap(res => {
        if (res.status === 'success' && res.data) {
          this.currentUser.set(res.data);
        }
      })
    );
  }

  logout(): void {
    this.http.post(`${this.api}/auth/logout`, {}).subscribe({
      next: () => this.clearSession(true),
      error: () => this.clearSession(true)
    });
  }

  clearSession(redirect = false): void {
    this.currentUser.set(null);
    if (redirect) {
      this.router.navigate(['/login']);
    }
  }

  register(formData: FormData): Observable<JSendResponse<string>> {
    return this.http.post<JSendResponse<string>>(`${this.api}/auth/register`, formData).pipe(
      tap(res => {
        if (res.status === 'success') {
          this.loadCurrentUser().subscribe();
        }
      })
    );
  }

  forgotPassword(email: string): Observable<JSendResponse<string>> {
    return this.http.post<JSendResponse<string>>(`${this.api}/auth/forgot-password`, { email });
  }

  resetPassword(token: string, newPassword: string): Observable<JSendResponse<string>> {
    return this.http.post<JSendResponse<string>>(`${this.api}/auth/reset-password`, { token, newPassword });
  }
}
