import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { Favorite } from '../models/favorite';
import { AuthService } from './auth.service';
import { FavoritesService } from './favorites.service';

@Component({ template: '' })
class Blank {}

const FCSB: Favorite = { type: 'team', sport: 'football', id: 559, name: 'FCSB', logo: null };
const LIGA: Favorite = {
  type: 'competition',
  sport: 'football',
  id: 283,
  name: 'Liga I',
  logo: null,
};

describe('FavoritesService', () => {
  let http: HttpTestingController;
  let favorites: FavoritesService;
  let auth: AuthService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([
          { path: 'standings', component: Blank },
          { path: 'login', component: Blank },
        ]),
      ],
    });
    http = TestBed.inject(HttpTestingController);
    favorites = TestBed.inject(FavoritesService);
    auth = TestBed.inject(AuthService);
  });

  afterEach(() => http.verify());

  function logIn(saved: Favorite[] = []): void {
    auth.login('ana@example.com', 'parola123').subscribe();
    http.expectOne('/api/auth/login').flush({ email: 'ana@example.com' });
    TestBed.tick();
    http.expectOne('/api/favorites').flush(saved);
  }

  it('loads the account favorites after login and forgets them after logout', () => {
    logIn([FCSB]);
    expect(favorites.isFavorite(FCSB)).toBe(true);
    expect(favorites.isFavorite(LIGA)).toBe(false);

    auth.logout().subscribe();
    http.expectOne('/api/auth/logout').flush(null);
    TestBed.tick();
    expect(favorites.favorites()).toEqual([]);
  });

  it('adds and removes with the item details', () => {
    logIn();
    favorites.toggle(LIGA);
    const put = http.expectOne('/api/favorites/competition/football/283');
    expect(put.request.method).toBe('PUT');
    expect(put.request.body).toEqual({ name: 'Liga I', logo: null });
    expect(favorites.isFavorite(LIGA)).toBe(true);
    put.flush(LIGA);

    favorites.toggle(LIGA);
    const remove = http.expectOne('/api/favorites/competition/football/283');
    expect(remove.request.method).toBe('DELETE');
    expect(favorites.isFavorite(LIGA)).toBe(false);
    remove.flush(null);
  });

  it('puts the star back and shows the server message when saving fails', () => {
    logIn();
    favorites.toggle(FCSB);
    http
      .expectOne('/api/favorites/team/football/559')
      .flush(
        { detail: 'Ați atins limita de 200 de favorite.' },
        { status: 409, statusText: 'Conflict' },
      );
    expect(favorites.isFavorite(FCSB)).toBe(false);
    expect(favorites.error()).toBe('Ați atins limita de 200 de favorite.');
  });

  it('sends a visitor to login and back to the page with the star', async () => {
    const router = TestBed.inject(Router);
    await router.navigateByUrl('/standings');
    favorites.toggle(FCSB);
    await new Promise((resolve) => setTimeout(resolve));
    expect(router.url).toBe('/login?returnUrl=%2Fstandings&reason=favorites');
    http.expectNone('/api/favorites/team/football/559');
  });
});
