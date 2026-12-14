import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { SiteSettings } from '../models/settings';
import { SiteSettingsService } from './site-settings.service';
import { SportSelectionService } from './sport-selection.service';

const SETTINGS: SiteSettings = {
  sports: [
    { id: 'football', enabled: true },
    { id: 'basketball', enabled: true },
    { id: 'hockey', enabled: false },
  ],
  popularCompetitions: [
    { sport: 'football', id: 39, name: 'Premier League' },
    { sport: 'hockey', id: 1, name: 'Liga' },
    { sport: 'football', id: 283, name: 'Liga I' },
  ],
};

describe('SiteSettingsService', () => {
  let http: HttpTestingController;
  let site: SiteSettingsService;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    site = TestBed.inject(SiteSettingsService);
  });

  afterEach(() => {
    http.verify();
    localStorage.clear();
  });

  it('shows only enabled sports and moves away from a sport an admin turned off', () => {
    const selection = TestBed.inject(SportSelectionService);
    selection.selectSport('hockey');
    site.load();
    http.expectOne('/api/settings').flush(SETTINGS);
    TestBed.tick();
    expect(site.enabledSports().map((sport) => sport.id)).toEqual(['football', 'basketball']);
    expect(selection.selectedSport()).toBe('football');
  });

  it('ranks popular competitions per sport in the admin order', () => {
    site.load();
    http.expectOne('/api/settings').flush(SETTINGS);
    expect(site.popularRank('football', 39)).toBe(0);
    expect(site.popularRank('football', 283)).toBe(1);
    expect(site.popularRank('football', 1)).toBe(-1);
    expect(site.isPopular('hockey', 1)).toBe(true);
  });

  it('keeps every sport on when settings cannot be loaded', () => {
    site.load();
    http.expectOne('/api/settings').flush(null, { status: 503, statusText: 'Unavailable' });
    expect(site.enabledSports().length).toBe(3);
  });

  it('applies the settings returned by an admin change straight away', () => {
    site.setSportEnabled('hockey', false).subscribe();
    const put = http.expectOne('/api/admin/sports/hockey');
    expect(put.request.method).toBe('PUT');
    expect(put.request.body).toEqual({ enabled: false });
    put.flush(SETTINGS);
    expect(site.enabledSports().some((sport) => sport.id === 'hockey')).toBe(false);

    site.addPopular('basketball', 12, 'NBA').subscribe();
    const add = http.expectOne('/api/admin/popular/basketball/12');
    expect(add.request.body).toEqual({ name: 'NBA' });
    add.flush({ ...SETTINGS, popularCompetitions: [{ sport: 'basketball', id: 12, name: 'NBA' }] });
    expect(site.isPopular('basketball', 12)).toBe(true);
  });
});
