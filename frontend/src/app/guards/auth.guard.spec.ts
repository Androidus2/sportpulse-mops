import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { AuthService } from '../services/auth.service';
import { authGuard } from './auth.guard';

@Component({ template: '' })
class Blank {}

const settle = () => new Promise((resolve) => setTimeout(resolve));

describe('authGuard', () => {
  let http: HttpTestingController;
  let router: Router;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([
          { path: 'favorites', component: Blank, canActivate: [authGuard] },
          { path: 'login', component: Blank },
          { path: '', component: Blank },
        ]),
      ],
    });
    http = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
  });

  it('sends a visitor to the login page and remembers where they were going', async () => {
    const navigation = router.navigateByUrl('/favorites');
    await settle();
    http.expectOne('/api/auth/me').flush({}, { status: 401, statusText: 'Unauthorized' });
    await navigation;
    expect(router.url).toBe('/login?returnUrl=%2Ffavorites');
  });

  it('lets a logged-in user in and blocks them again after logout', async () => {
    const navigation = router.navigateByUrl('/favorites');
    await settle();
    http.expectOne('/api/auth/me').flush({ email: 'ana@example.com' });
    await navigation;
    expect(router.url).toBe('/favorites');

    TestBed.inject(AuthService).logout().subscribe();
    http.expectOne('/api/auth/logout').flush(null, { status: 204, statusText: 'No Content' });
    await router.navigateByUrl('/');
    await router.navigateByUrl('/favorites');
    expect(router.url).toBe('/login?returnUrl=%2Ffavorites');
    http.verify();
  });
});
