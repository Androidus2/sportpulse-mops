import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { AuthService } from '../../services/auth.service';
import { FavoritesService } from '../../services/favorites.service';
import { FavoriteStar } from './favorite-star';

describe('FavoriteStar', () => {
  it('shows the saved state and toggles it without following a surrounding link', () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    const http = TestBed.inject(HttpTestingController);
    TestBed.inject(FavoritesService);
    TestBed.inject(AuthService).login('ana@example.com', 'parola123').subscribe();
    http.expectOne('/api/auth/login').flush({ email: 'ana@example.com' });
    TestBed.tick();
    http.expectOne('/api/favorites').flush([]);

    const fixture = TestBed.createComponent(FavoriteStar);
    fixture.componentRef.setInput('type', 'team');
    fixture.componentRef.setInput('sport', 'football');
    fixture.componentRef.setInput('itemId', 559);
    fixture.componentRef.setInput('name', 'FCSB');
    fixture.detectChanges();
    const button = fixture.nativeElement.querySelector('button') as HTMLButtonElement;
    expect(button.getAttribute('aria-pressed')).toBe('false');
    expect(button.getAttribute('aria-label')).toBe('Adaugă FCSB la favorite');

    const click = new MouseEvent('click', { bubbles: true, cancelable: true });
    button.dispatchEvent(click);
    fixture.detectChanges();
    expect(click.defaultPrevented).toBe(true);
    expect(button.getAttribute('aria-pressed')).toBe('true');
    expect(button.getAttribute('aria-label')).toBe('Elimină FCSB din favorite');
    http.expectOne('/api/favorites/team/football/559').flush({});
    http.verify();
  });
});
