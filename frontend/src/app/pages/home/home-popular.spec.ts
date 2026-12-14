import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { FixtureCompetition, FixturesResponse } from '../../models/fixture';
import { AuthService } from '../../services/auth.service';
import { SiteSettingsService } from '../../services/site-settings.service';
import { Home } from './home';

function competition(id: number, name: string): FixtureCompetition {
  return {
    id,
    name,
    country: 'Țară',
    logo: null,
    round: null,
    matches: [
      {
        id: id * 10,
        homeTeam: 'A',
        awayTeam: 'B',
        homeLogo: null,
        awayLogo: null,
        homeScore: null,
        awayScore: null,
        kickoff: '2026-12-14T18:00:00Z',
        status: 'NS',
        elapsed: null,
      },
    ],
  };
}

describe('Home with popular competitions', () => {
  function open(admin: boolean) {
    localStorage.clear();
    TestBed.configureTestingModule({
      imports: [Home],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    const http = TestBed.inject(HttpTestingController);
    TestBed.inject(SiteSettingsService).load();
    http.expectOne('/api/settings').flush({
      sports: [
        { id: 'football', enabled: true },
        { id: 'basketball', enabled: true },
        { id: 'hockey', enabled: true },
      ],
      popularCompetitions: [
        { sport: 'football', id: 283, name: 'Liga I' },
        { sport: 'football', id: 39, name: 'Premier League' },
      ],
    });
    if (admin) {
      TestBed.inject(AuthService).login('boss@example.com', 'parola123').subscribe();
      http.expectOne('/api/auth/login').flush({ email: 'boss@example.com', admin: true });
    }
    const fixture = TestBed.createComponent(Home);
    fixture.detectChanges();
    http.expectOne('/api/health').flush({ status: 'UP' });
    const schedule: FixturesResponse = {
      updatedAt: '2026-12-14T09:00:00Z',
      stale: false,
      competitions: [
        competition(1, 'Alta'),
        competition(39, 'Premier League'),
        competition(283, 'Liga I'),
      ],
    };
    http.expectOne((request) => request.url === '/api/fixtures').flush(schedule);
    fixture.detectChanges();
    return { fixture, http, page: fixture.nativeElement as HTMLElement };
  }

  it('shows popular competitions first, in the admin order', () => {
    const { page } = open(false);
    const names = [...page.querySelectorAll('.league-header h3')].map((node) =>
      node.textContent?.trim(),
    );
    expect(names).toEqual(['Liga I', 'Premier League', 'Alta']);
    expect(page.querySelector('.popular-btn')).toBeNull();
  });

  it('lets an admin mark a competition as popular from the match list', () => {
    const { fixture, http, page } = open(true);
    const button = page.querySelector(
      '[aria-label="Marchează Alta ca populară"]',
    ) as HTMLButtonElement;
    expect(button.getAttribute('aria-pressed')).toBe('false');
    button.click();
    const add = http.expectOne('/api/admin/popular/football/1');
    expect(add.request.body).toEqual({ name: 'Alta' });
    add.flush({
      sports: [{ id: 'football', enabled: true }],
      popularCompetitions: [{ sport: 'football', id: 1, name: 'Alta' }],
    });
    fixture.detectChanges();
    expect(page.querySelector('.league-header h3')?.textContent?.trim()).toBe('Alta');
  });
});
