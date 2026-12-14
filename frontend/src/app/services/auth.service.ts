import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, catchError, finalize, map, of, shareReplay, tap } from 'rxjs';

import { AuthUser } from '../models/auth';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  // undefined: not checked yet, null: visitor, AuthUser: logged in.
  private readonly state = signal<AuthUser | null | undefined>(undefined);
  private pendingCheck: Observable<AuthUser | null> | null = null;

  readonly user = computed(() => this.state() ?? null);
  readonly isAuthenticated = computed(() => !!this.state());
  readonly isAdmin = computed(() => !!this.state()?.admin);

  ensureLoaded(): Observable<AuthUser | null> {
    const current = this.state();
    if (current !== undefined) return of(current);
    this.pendingCheck ??= this.http.get<AuthUser>('/api/auth/me').pipe(
      catchError(() => of(null)),
      tap((user) => this.state.set(user)),
      finalize(() => (this.pendingCheck = null)),
      shareReplay(1),
    );
    return this.pendingCheck;
  }

  register(email: string, password: string): Observable<AuthUser> {
    return this.http
      .post<AuthUser>('/api/auth/register', { email, password })
      .pipe(tap((user) => this.state.set(user)));
  }

  login(email: string, password: string): Observable<AuthUser> {
    return this.http
      .post<AuthUser>('/api/auth/login', { email, password })
      .pipe(tap((user) => this.state.set(user)));
  }

  updateTimeZone(timeZone: string): Observable<AuthUser> {
    return this.http
      .put<AuthUser>('/api/auth/me/timezone', { timeZone })
      .pipe(tap((user) => this.state.set(user)));
  }

  logout(): Observable<void> {
    this.state.set(null);
    return this.http.post<void>('/api/auth/logout', {}).pipe(
      map(() => undefined),
      catchError(() => of(undefined)),
    );
  }
}
