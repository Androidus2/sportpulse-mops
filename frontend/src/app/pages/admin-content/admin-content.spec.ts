import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { SiteSettings } from '../../models/settings';
import { SiteSettingsService } from '../../services/site-settings.service';
import { AdminContent } from './admin-content';

const ALL_ON: SiteSettings = {
  sports: [
    { id: 'football', enabled: true },
    { id: 'basketball', enabled: true },
    { id: 'hockey', enabled: true },
  ],
  popularCompetitions: [{ sport: 'football', id: 283, name: 'Liga I' }],
};

describe('Admin content page', () => {
  function open() {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    const http = TestBed.inject(HttpTestingController);
    TestBed.inject(SiteSettingsService).load();
    http.expectOne('/api/settings').flush(ALL_ON);
    const fixture = TestBed.createComponent(AdminContent);
    fixture.detectChanges();
    return { fixture, http, page: fixture.nativeElement as HTMLElement };
  }

  function checkbox(page: HTMLElement, label: string): HTMLInputElement {
    const item = [...page.querySelectorAll('.toggles label')].find((node) =>
      node.textContent?.includes(label),
    );
    return item!.querySelector('input') as HTMLInputElement;
  }

  it('turns a sport off and shows the result', () => {
    const { fixture, http, page } = open();
    const hockey = checkbox(page, 'Hochei');
    hockey.checked = false;
    hockey.dispatchEvent(new Event('change'));
    const put = http.expectOne('/api/admin/sports/hockey');
    expect(put.request.body).toEqual({ enabled: false });
    put.flush({
      ...ALL_ON,
      sports: ALL_ON.sports.map((s) => ({ ...s, enabled: s.id !== 'hockey' })),
    });
    fixture.detectChanges();
    expect(page.querySelector('[role="status"]')?.textContent).toContain('Hochei: dezactivat');
    http.verify();
  });

  it('shows the refusal for the last active sport and puts the checkbox back', () => {
    const { fixture, http, page } = open();
    const football = checkbox(page, 'Fotbal');
    football.checked = false;
    football.dispatchEvent(new Event('change'));
    http
      .expectOne('/api/admin/sports/football')
      .flush(
        { detail: 'Cel puțin un sport trebuie să rămână activ.' },
        { status: 409, statusText: 'Conflict' },
      );
    fixture.detectChanges();
    expect(page.querySelector('[role="alert"]')?.textContent).toContain('Cel puțin un sport');
    expect(football.checked).toBe(true);
  });

  it('adds and removes popular competitions', () => {
    const { fixture, http, page } = open();
    expect(page.querySelector('.popular-list')?.textContent).toContain('Liga I');

    const form = page.querySelector('form') as HTMLFormElement;
    const [idInput, nameInput] = [...form.querySelectorAll('input')] as HTMLInputElement[];
    form.dispatchEvent(new Event('submit'));
    fixture.detectChanges();
    expect(page.querySelector('[role="alert"]')?.textContent).toContain('identificator numeric');
    http.expectNone('/api/admin/popular/football/0');

    idInput.value = '39';
    idInput.dispatchEvent(new Event('input'));
    nameInput.value = 'Premier League';
    nameInput.dispatchEvent(new Event('input'));
    form.dispatchEvent(new Event('submit'));
    const add = http.expectOne('/api/admin/popular/football/39');
    expect(add.request.body).toEqual({ name: 'Premier League' });
    add.flush({
      ...ALL_ON,
      popularCompetitions: [
        ...ALL_ON.popularCompetitions,
        { sport: 'football', id: 39, name: 'Premier League' },
      ],
    });
    fixture.detectChanges();
    expect(page.querySelector('.popular-list')?.textContent).toContain('Premier League');

    (page.querySelector('[aria-label="Elimină Liga I din populare"]') as HTMLButtonElement).click();
    const remove = http.expectOne('/api/admin/popular/football/283');
    expect(remove.request.method).toBe('DELETE');
    remove.flush({ ...ALL_ON, popularCompetitions: [] });
    fixture.detectChanges();
    expect(page.textContent).toContain('Nu există competiții populare.');
    http.verify();
  });
});
