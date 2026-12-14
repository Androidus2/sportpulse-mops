import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { AuthService } from './auth.service';

describe('AuthService', () => {
  let http: HttpTestingController;
  let auth: AuthService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    auth = TestBed.inject(AuthService);
  });

  afterEach(() => http.verify());

  it('treats a 401 from /me as a visitor and asks the server only once', () => {
    const results: unknown[] = [];
    auth.ensureLoaded().subscribe((user) => results.push(user));
    auth.ensureLoaded().subscribe((user) => results.push(user));
    http.expectOne('/api/auth/me').flush({}, { status: 401, statusText: 'Unauthorized' });
    auth.ensureLoaded().subscribe((user) => results.push(user));
    expect(results).toEqual([null, null, null]);
    expect(auth.isAuthenticated()).toBe(false);
  });

  it('keeps the user after login and registration', () => {
    auth.login('ana@example.com', 'parola123').subscribe();
    const login = http.expectOne('/api/auth/login');
    expect(login.request.method).toBe('POST');
    expect(login.request.body).toEqual({ email: 'ana@example.com', password: 'parola123' });
    login.flush({ email: 'ana@example.com' });
    expect(auth.user()).toEqual({ email: 'ana@example.com' });

    auth.register('ion@example.com', 'parola123').subscribe();
    http
      .expectOne('/api/auth/register')
      .flush({ email: 'ion@example.com' }, { status: 201, statusText: 'Created' });
    expect(auth.user()?.email).toBe('ion@example.com');
  });

  it('keeps the session visible when logout fails and clears it after a successful retry', () => {
    auth.login('ana@example.com', 'parola123').subscribe();
    http.expectOne('/api/auth/login').flush({ email: 'ana@example.com' });
    let done = false;
    auth.logout().subscribe(() => (done = true));
    expect(auth.logoutPending()).toBe(true);
    expect(auth.isAuthenticated()).toBe(true);
    auth.logout().subscribe();
    http.expectOne('/api/auth/logout').flush(null, { status: 503, statusText: 'Unavailable' });
    expect(done).toBe(false);
    expect(auth.isAuthenticated()).toBe(true);
    expect(auth.logoutPending()).toBe(false);
    expect(auth.logoutError()).toBe('Delogarea nu a reușit. Încercați din nou.');

    auth.logout().subscribe(() => (done = true));
    expect(auth.logoutError()).toBeNull();
    http.expectOne('/api/auth/logout').flush(null, { status: 204, statusText: 'No Content' });
    expect(done).toBe(true);
    expect(auth.isAuthenticated()).toBe(false);
    expect(auth.logoutPending()).toBe(false);
  });
});
