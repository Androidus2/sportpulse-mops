import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { AuthUser } from '../models/auth';
import { AuthService } from './auth.service';
import { TimezoneAccountSync } from './timezone-account-sync.service';
import { TimezoneService } from './timezone.service';

describe('TimezoneAccountSync', () => {
  let http: HttpTestingController;
  let auth: AuthService;
  let timezone: TimezoneService;
  let sync: TimezoneAccountSync;

  function setUp(localChoice: string | null = null): void {
    localStorage.clear();
    if (localChoice) localStorage.setItem('sportpulse.timezone', localChoice);
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    auth = TestBed.inject(AuthService);
    timezone = TestBed.inject(TimezoneService);
    sync = TestBed.inject(TimezoneAccountSync);
    TestBed.tick();
  }

  function logIn(account: AuthUser): void {
    auth.login(account.email, 'parola123').subscribe();
    http.expectOne('/api/auth/login').flush(account);
    TestBed.tick();
  }

  function expectSaved(value: string, response?: AuthUser): void {
    const request = http.expectOne('/api/auth/me/timezone');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({ timeZone: value });
    request.flush(response ?? { email: 'ana@example.com', timeZone: value });
    TestBed.tick();
  }

  afterEach(() => {
    http.verify();
    localStorage.clear();
  });

  it('applies the account time zone at login without saving it back', () => {
    setUp('UTC');
    logIn({ email: 'ana@example.com', timeZone: 'America/New_York' });
    expect(timezone.timeZone()).toBe('America/New_York');
    expect(localStorage.getItem('sportpulse.timezone')).toBe('America/New_York');
    http.expectNone('/api/auth/me/timezone');
  });

  it('an account set to Automat switches this browser back to the detected zone', () => {
    setUp('UTC');
    logIn({ email: 'ana@example.com', timeZone: 'auto' });
    expect(timezone.selectedValue()).toBe('');
    expect(timezone.timeZone()).toBe(timezone.detectedTimeZone);
  });

  it('copies this browser choice to an account that has none', () => {
    setUp('Asia/Tokyo');
    logIn({ email: 'ana@example.com', timeZone: null });
    expectSaved('Asia/Tokyo');
    expect(timezone.timeZone()).toBe('Asia/Tokyo');
  });

  it('copies Automat when the browser has no manual choice', () => {
    setUp();
    logIn({ email: 'ana@example.com', timeZone: null });
    expectSaved('auto');
  });

  it('saves changes while logged in, keeps the choice after logout and stops saving', () => {
    setUp();
    logIn({ email: 'ana@example.com', timeZone: 'UTC' });
    timezone.selectTimezone('Europe/Bucharest');
    TestBed.tick();
    expectSaved('Europe/Bucharest');
    timezone.selectTimezone('');
    TestBed.tick();
    expectSaved('auto');

    timezone.selectTimezone('Pacific/Kiritimati');
    TestBed.tick();
    expectSaved('Pacific/Kiritimati');
    auth.logout().subscribe();
    http.expectOne('/api/auth/logout').flush(null);
    TestBed.tick();
    expect(timezone.timeZone()).toBe('Pacific/Kiritimati');

    timezone.selectTimezone('UTC');
    TestBed.tick();
    http.expectNone('/api/auth/me/timezone');
  });

  it('reports when the account could not be updated and keeps the local choice', () => {
    setUp();
    logIn({ email: 'ana@example.com', timeZone: 'UTC' });
    timezone.selectTimezone('Asia/Kolkata');
    TestBed.tick();
    http
      .expectOne('/api/auth/me/timezone')
      .flush({ detail: 'x' }, { status: 503, statusText: 'Unavailable' });
    TestBed.tick();
    expect(sync.saveFailed()).toBe(true);
    expect(timezone.timeZone()).toBe('Asia/Kolkata');
  });

  it('ignores an invalid zone stored on the account and saves the browser choice instead', () => {
    setUp('UTC');
    logIn({ email: 'ana@example.com', timeZone: 'Mars/Olympus' });
    expectSaved('UTC');
  });
});
