import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { SquadResponse } from '../../models/player';
import { TeamSquad } from './team-squad';

const SQUAD: SquadResponse = {
  sport: 'football',
  teamId: 559,
  groups: [
    {
      key: 'goalkeepers',
      label: 'Portari',
      players: [
        {
          id: 1,
          name: 'Ș. Târnovanu',
          number: 32,
          age: 25,
          photo: 'https://x/1.png',
          position: 'Portar',
        },
      ],
    },
    { key: 'defenders', label: 'Fundași', players: [] },
    {
      key: 'attackers',
      label: 'Atacanți',
      players: [
        { id: 9, name: 'D. Bîrligea', number: 9, age: 26, photo: null, position: 'Atacant' },
        { id: 11, name: 'Fără număr', number: null, age: null, photo: null, position: 'Atacant' },
      ],
    },
  ],
  message: null,
  updatedAt: '2026-12-14T10:00:00Z',
  stale: false,
};

describe('TeamSquad', () => {
  let http: HttpTestingController;

  function open(sport = 'football', teamId = 559): ComponentFixture<TeamSquad> {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(TeamSquad);
    fixture.componentRef.setInput('sport', sport);
    fixture.componentRef.setInput('teamId', teamId);
    fixture.detectChanges();
    return fixture;
  }

  it('groups players by position with photo, name, number and age', () => {
    const fixture = open();
    http.expectOne('/api/teams/football/559/squad').flush(SQUAD);
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;

    const headings = [...page.querySelectorAll('h3')].map((h) =>
      h.textContent?.replace(/\s+/g, ' ').trim(),
    );
    expect(headings).toEqual(['Portari 1', 'Fundași 0', 'Atacanți 2']);

    const keeper = page
      .querySelector('#squad-goalkeepers')!
      .parentElement!.querySelector('.player-card')!;
    expect(keeper.querySelector('img')?.getAttribute('src')).toBe('https://x/1.png');
    expect(keeper.textContent).toContain('Ș. Târnovanu');
    expect(keeper.textContent).toContain('#32');
    expect(keeper.textContent).toContain('25 ani');

    const unknown = [...page.querySelectorAll('.player-card')].at(-1)!;
    expect(unknown.textContent).toContain('#—');
    expect(unknown.textContent).toContain('Vârstă —');
    http.verify();
  });

  it('links every player to their profile page', () => {
    const fixture = open();
    http.expectOne('/api/teams/football/559/squad').flush(SQUAD);
    fixture.detectChanges();
    const links = [...(fixture.nativeElement as HTMLElement).querySelectorAll('a.player-card')].map(
      (link) => link.getAttribute('href'),
    );
    expect(links).toEqual(['/players/football/1', '/players/football/9', '/players/football/11']);
  });

  it('shows the server message when the squad is unavailable', () => {
    const fixture = open('hockey', 7);
    http.expectOne('/api/teams/hockey/7/squad').flush({
      ...SQUAD,
      sport: 'hockey',
      groups: [],
      message: 'Lotul de jucători este disponibil momentan doar pentru fotbal.',
    });
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('doar pentru fotbal');
  });

  it('shows the error detail with a retry button', () => {
    const fixture = open();
    http
      .expectOne('/api/teams/football/559/squad')
      .flush(
        { detail: 'Planul API-Sports nu permite accesul la lotul echipei.' },
        { status: 502, statusText: 'Bad Gateway' },
      );
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;
    expect(page.querySelector('[role="alert"]')?.textContent).toContain('lotul echipei');
    (page.querySelector('.retry-btn') as HTMLButtonElement).click();
    fixture.detectChanges();
    http.expectOne('/api/teams/football/559/squad').flush(SQUAD);
  });
});
