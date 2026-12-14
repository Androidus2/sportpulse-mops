import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { LineupsResponse } from '../../models/player';
import { MatchLineups } from './match-lineups';

const LINEUPS: LineupsResponse = {
  sport: 'football',
  matchId: 99,
  teams: [
    {
      teamId: 559,
      team: 'FCSB',
      logo: null,
      formation: '4-3-3',
      coach: { id: 8, name: 'Elias Charalambous', photo: null },
      startXI: [
        { id: 1, name: 'Ș. Târnovanu', number: 32, position: 'Portar', grid: '1:1' },
        { id: 2, name: 'V. Crețu', number: 2, position: 'Fundaș', grid: '2:1' },
        { id: 3, name: 'S. Dawa', number: 4, position: 'Fundaș', grid: '2:2' },
        { id: 9, name: 'D. Bîrligea', number: 9, position: 'Atacant', grid: '3:1' },
      ],
      substitutes: [{ id: 20, name: 'L. Zima', number: 34, position: 'Portar', grid: null }],
    },
    {
      teamId: 10,
      team: 'Rapid',
      logo: null,
      formation: '3-5-2',
      coach: null,
      startXI: [{ id: null, name: 'Necunoscut', number: 7, position: 'Mijlocaș', grid: null }],
      substitutes: [],
    },
  ],
  message: null,
  updatedAt: '2026-12-14T10:00:00Z',
  stale: false,
};

describe('MatchLineups', () => {
  let http: HttpTestingController;

  function open(): ComponentFixture<MatchLineups> {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(MatchLineups);
    fixture.componentRef.setInput('sport', 'football');
    fixture.componentRef.setInput('matchId', 99);
    fixture.detectChanges();
    return fixture;
  }

  it('shows the formation, starters with number and position, substitutes and coach', () => {
    const fixture = open();
    http.expectOne('/api/matches/football/99/lineups').flush(LINEUPS);
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;
    const [home, away] = [...page.querySelectorAll('.team-lineup')] as HTMLElement[];

    expect(home.querySelector('.formation')?.textContent?.trim()).toBe('4-3-3');
    const starters = [...home.querySelectorAll('.starters li')].map((li) =>
      [...li.children].map((part) => part.textContent?.trim()),
    );
    expect(starters[0]).toEqual(['32', 'Ș. Târnovanu', 'Portar']);
    expect(starters).toHaveLength(4);
    expect(home.querySelector('.substitutes')?.textContent).toContain('L. Zima');
    expect(home.querySelector('.coach')?.textContent).toContain('Elias Charalambous');

    expect(away.querySelector('.formation')?.textContent?.trim()).toBe('3-5-2');
    expect(away.querySelector('.coach')?.textContent?.trim()).toBe('—');
    expect(away.textContent).toContain('Nu sunt rezerve anunțate.');
    http.verify();
  });

  it('draws the pitch with the goalkeeper in the bottom row, only when every starter has a grid', () => {
    const fixture = open();
    http.expectOne('/api/matches/football/99/lineups').flush(LINEUPS);
    fixture.detectChanges();
    const pitches = (fixture.nativeElement as HTMLElement).querySelectorAll('.pitch');
    expect(pitches).toHaveLength(1);
    const rows = [...pitches[0].querySelectorAll('.pitch-row')].map((row) =>
      [...row.querySelectorAll('.shirt')].map((shirt) => shirt.textContent?.trim()),
    );
    expect(rows).toEqual([['9'], ['2', '4'], ['32']]);
  });

  it('links players to their profiles when the id is known', () => {
    const fixture = open();
    http.expectOne('/api/matches/football/99/lineups').flush(LINEUPS);
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;
    expect(page.querySelector('.starters a[href="/players/football/9"]')?.textContent).toBe(
      'D. Bîrligea',
    );
    expect(page.querySelector('.substitutes a[href="/players/football/20"]')).not.toBeNull();
    const away = page.querySelectorAll('.team-lineup')[1];
    expect(away.querySelector('.starters a')).toBeNull();
  });

  it('shows "Formațiile nu sunt disponibile încă" when they are not published', () => {
    const fixture = open();
    http
      .expectOne('/api/matches/football/99/lineups')
      .flush({ ...LINEUPS, teams: [], message: 'Formațiile nu sunt disponibile încă' });
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;
    expect(page.textContent).toContain('Formațiile nu sunt disponibile încă');
    expect(page.querySelector('.team-lineup')).toBeNull();
  });
});
