import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { AuthService } from '../../services/auth.service';
import { FavoritesService } from '../../services/favorites.service';
import { Favorites } from './favorites';

describe('Favorites page', () => {
  it('lists saved teams and competitions and removes one', () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    const http = TestBed.inject(HttpTestingController);
    TestBed.inject(FavoritesService);
    TestBed.inject(AuthService).login('ana@example.com', 'parola123').subscribe();
    http.expectOne('/api/auth/login').flush({ email: 'ana@example.com' });
    TestBed.tick();
    http.expectOne('/api/favorites').flush([
      { type: 'competition', sport: 'football', id: 283, name: 'Liga I', logo: null },
      { type: 'team', sport: 'hockey', id: 7, name: 'Steaua', logo: null },
    ]);

    const fixture = TestBed.createComponent(Favorites);
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;
    expect(page.querySelector('[aria-label="Echipe"]')?.textContent).toContain('Steaua');
    expect(page.querySelector('[aria-label="Echipe"]')?.textContent).toContain('Hochei');
    expect(page.querySelector('a[href="/teams/hockey/7"]')).not.toBeNull();
    expect(page.querySelector('[aria-label="Competiții"]')?.textContent).toContain('Liga I');

    (page.querySelector('[aria-label="Elimină Liga I din favorite"]') as HTMLButtonElement).click();
    fixture.detectChanges();
    expect(page.querySelector('[aria-label="Competiții"]')).toBeNull();
    const remove = http.expectOne('/api/favorites/competition/football/283');
    expect(remove.request.method).toBe('DELETE');
    remove.flush(null);
    http.verify();
  });

  it('explains how to add favorites when there are none', () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    const fixture = TestBed.createComponent(Favorites);
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Nu aveți încă favorite');
  });
});
