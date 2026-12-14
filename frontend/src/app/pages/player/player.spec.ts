import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';

import { PlayerResponse } from '../../models/player';
import { Player } from './player';

const PLAYER: PlayerResponse = {
  sport: 'football',
  id: 7,
  name: 'D. Bîrligea',
  firstName: 'Daniel',
  lastName: 'Bîrligea',
  age: 26,
  birthDate: '2000-04-19',
  birthPlace: 'Cluj-Napoca, Romania',
  nationality: 'Romania',
  height: '185 cm',
  weight: '79 kg',
  position: 'Atacant',
  photo: 'https://x/7.png',
  seasons: [2025, 2024, 2023],
  season: 2025,
  totals: {
    appearances: 33,
    lineups: 30,
    minutes: 2700,
    goals: 17,
    assists: 6,
    yellowCards: 4,
    redCards: 1,
  },
  competitions: [
    {
      competition: 'Liga I',
      competitionLogo: null,
      country: 'Romania',
      teamId: 559,
      team: 'FCSB',
      teamLogo: null,
      stats: {
        appearances: 30,
        lineups: 28,
        minutes: 2500,
        goals: 15,
        assists: 5,
        yellowCards: 4,
        redCards: 1,
      },
    },
  ],
  statsMessage: null,
  updatedAt: '2026-12-14T10:00:00Z',
  stale: false,
};

describe('Player page', () => {
  let http: HttpTestingController;

  function open(sport: string, id: string, season?: string): ComponentFixture<Player> {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(Player);
    fixture.componentRef.setInput('sport', sport);
    fixture.componentRef.setInput('id', id);
    fixture.componentRef.setInput('season', season);
    fixture.detectChanges();
    return fixture;
  }

  it('shows name, age, nationality, height, position, photo and the season statistics', () => {
    const fixture = open('football', '7');
    http.expectOne('/api/players/football/7').flush(PLAYER);
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;

    expect(page.querySelector('h1')?.textContent).toContain('D. Bîrligea');
    expect(page.querySelector('.photo img')?.getAttribute('src')).toBe('https://x/7.png');
    const info = page.querySelector('.player-info')!.textContent!;
    expect(info).toContain('26 ani');
    expect(info).toContain('19.04.2000');
    expect(info).toContain('Romania');
    expect(info).toContain('185 cm');
    expect(info).toContain('Atacant');

    const totals = [...page.querySelectorAll('.totals li')].map((li) =>
      [...li.children].map((part) => part.textContent?.trim()).join(' '),
    );
    expect(totals).toEqual([
      '33 Meciuri',
      '2700 Minute',
      '17 Goluri',
      '6 Pase decisive',
      '4 Cartonașe galbene',
      '1 Cartonașe roșii',
    ]);
    expect(page.querySelector('tbody a[href="/teams/football/559"]')?.textContent).toBe('FCSB');
    http.verify();
  });

  it('offers the available seasons and navigates to the selected one', () => {
    const fixture = open('football', '7');
    http.expectOne('/api/players/football/7').flush(PLAYER);
    fixture.detectChanges();
    const select = (fixture.nativeElement as HTMLElement).querySelector(
      'select',
    ) as HTMLSelectElement;
    expect([...select.options].map((option) => option.textContent?.trim())).toEqual([
      '2025/2026',
      '2024/2025',
      '2023/2024',
    ]);
    expect(select.value).toBe('2025');

    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    select.value = '2023';
    select.dispatchEvent(new Event('change'));
    expect(navigate).toHaveBeenCalledWith([], {
      queryParams: { season: '2023' },
      queryParamsHandling: 'merge',
    });
  });

  it('reloads the statistics when the season changes and keeps the profile visible meanwhile', () => {
    const fixture = open('football', '7');
    http.expectOne('/api/players/football/7').flush(PLAYER);
    fixture.detectChanges();

    fixture.componentRef.setInput('season', '2023');
    fixture.detectChanges();
    const request = http.expectOne('/api/players/football/7?season=2023');
    const page = fixture.nativeElement as HTMLElement;
    expect(page.querySelector('h1')?.textContent).toContain('D. Bîrligea');
    expect(page.textContent).toContain('Se încarcă statisticile');

    request.flush({ ...PLAYER, season: 2023, totals: { ...PLAYER.totals!, goals: 3 } });
    fixture.detectChanges();
    expect(page.querySelectorAll('.totals li')[2].textContent).toContain('3');
  });

  it('shows an explicit message when the statistics are not available', () => {
    const fixture = open('football', '7', '2024');
    http.expectOne('/api/players/football/7?season=2024').flush({
      ...PLAYER,
      season: 2024,
      totals: null,
      competitions: [],
      statsMessage: 'Planul API-Sports nu permite accesul la statisticile din sezonul 2024/2025.',
    });
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;
    expect(page.querySelector('.stats-missing')?.textContent).toContain('sezonul 2024/2025');
    expect(page.querySelector('h1')?.textContent).toContain('D. Bîrligea');
    expect(page.querySelector('table')).toBeNull();
  });

  it('shows a not-found message and rejects invalid addresses without calling the server', () => {
    const fixture = open('football', '7');
    http
      .expectOne('/api/players/football/7')
      .flush({ detail: 'Jucătorul nu a fost găsit.' }, { status: 404, statusText: 'Not Found' });
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'Jucătorul nu a fost găsit.',
    );

    fixture.componentRef.setInput('id', 'abc');
    fixture.detectChanges();
    http.expectNone(() => true);
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('invalid');
  });
});
