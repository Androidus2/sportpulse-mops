import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { TeamMatch, TeamResponse } from '../../models/team';
import { Team } from './team';

function match(id: number, overrides: Partial<TeamMatch> = {}): TeamMatch {
  return {
    id,
    kickoff: '2026-12-10T18:00:00Z',
    competition: 'Liga I',
    opponentId: 10 + id,
    opponent: `Adversar ${id}`,
    opponentLogo: null,
    home: true,
    goalsFor: null,
    goalsAgainst: null,
    outcome: null,
    status: 'NS',
    ...overrides,
  };
}

const FCSB: TeamResponse = {
  sport: 'football',
  id: 559,
  name: 'FCSB',
  logo: null,
  country: 'Romania',
  founded: 1947,
  venue: 'Arena Națională',
  venueCity: 'București',
  lastResults: [
    match(1, { outcome: 'W', goalsFor: 2, goalsAgainst: 0, status: 'FT' }),
    match(2, { outcome: 'D', goalsFor: 1, goalsAgainst: 1, status: 'FT', home: false }),
    match(3, { outcome: 'L', goalsFor: 0, goalsAgainst: 3, status: 'FT' }),
  ],
  nextMatches: [match(4, { kickoff: '2026-12-20T17:30:00Z', home: false })],
  resultsError: null,
  fixturesError: null,
  updatedAt: '2026-12-14T10:00:00Z',
  stale: false,
};

describe('Team page', () => {
  let http: HttpTestingController;

  function open(sport: string, id: string): ComponentFixture<Team> {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    localStorage.setItem('sportpulse.timezone', 'Europe/Bucharest');
    const fixture = TestBed.createComponent(Team);
    fixture.componentRef.setInput('sport', sport);
    fixture.componentRef.setInput('id', id);
    fixture.detectChanges();
    return fixture;
  }

  afterEach(() => localStorage.clear());

  it('shows the team details, last results with V/E/Î and next matches with date and opponent', () => {
    const fixture = open('football', '559');
    http.expectOne('/api/teams/football/559').flush(FCSB);
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;

    expect(page.querySelector('h1')?.textContent).toContain('FCSB');
    expect(page.querySelector('.team-info')?.textContent).toContain('Romania');
    expect(page.querySelector('.team-info')?.textContent).toContain('1947');
    expect(page.querySelector('.team-info')?.textContent).toContain('Arena Națională');

    const outcomes = [...page.querySelectorAll('.outcome')].map((badge) =>
      badge.textContent?.trim(),
    );
    expect(outcomes).toEqual(['V', 'E', 'Î']);
    expect(page.querySelector('.outcome-l')?.getAttribute('aria-label')).toBe('Înfrângere');
    expect(page.querySelector('a[href="/matches/football/1"]')?.textContent).toContain('2 – 0');

    const upcoming = page.querySelector('.match-list.upcoming') as HTMLElement;
    expect(upcoming.textContent).toContain('@ Adversar 4');
    expect(upcoming.textContent).toContain('20.12.2026');
    expect(upcoming.textContent).toContain('19:30');
    expect(page.querySelector('app-favorite-star button')?.getAttribute('aria-label')).toBe(
      'Adaugă FCSB la favorite',
    );
    expect(page.querySelector('app-team-squad')).not.toBeNull();
    http.expectOne('/api/teams/football/559/squad');
    http.verify();
  });

  it('shows a section message when the plan refuses one part and keeps the rest', () => {
    const fixture = open('football', '559');
    http.expectOne('/api/teams/football/559').flush({
      ...FCSB,
      lastResults: [],
      resultsError: 'Planul API-Sports nu permite accesul la ultimele rezultate ale echipei.',
    });
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;
    expect(page.textContent).toContain('nu permite accesul la ultimele rezultate');
    expect(page.querySelector('.match-list.upcoming')).not.toBeNull();
  });

  it('rejects an invalid address without calling the server', () => {
    const fixture = open('tennis', '559');
    http.expectNone('/api/teams/tennis/559');
    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'identificator de echipă invalid',
    );
  });

  it('shows a not-found message for an unknown team', () => {
    const fixture = open('hockey', '9');
    http
      .expectOne('/api/teams/hockey/9')
      .flush({ detail: 'Echipa nu a fost găsită.' }, { status: 404, statusText: 'Not Found' });
    fixture.detectChanges();
    expect(
      (fixture.nativeElement as HTMLElement).querySelector('[role="alert"]')?.textContent,
    ).toContain('Echipa nu a fost găsită.');
  });
});
