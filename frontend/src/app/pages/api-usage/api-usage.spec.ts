import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { ApiUsageReport, SportUsage } from '../../models/api-usage';
import { ApiUsage } from './api-usage';

function sport(overrides: Partial<SportUsage>): SportUsage {
  return {
    sport: 'football',
    dailyLimit: 100,
    limitFromProvider: true,
    usedToday: 12,
    providerUsedToday: 12,
    remaining: 88,
    percentUsed: 12,
    warning: false,
    providerError: null,
    days: ['08', '09', '10', '11', '12', '13', '14'].map((day, index) => ({
      date: `2026-12-${day}`,
      requests: index * 2,
    })),
    ...overrides,
  };
}

const REPORT: ApiUsageReport = {
  warningPercent: 80,
  generatedAt: '2026-12-14T10:00:00Z',
  sports: [
    sport({}),
    sport({
      sport: 'basketball',
      usedToday: 10,
      providerUsedToday: 85,
      remaining: 15,
      percentUsed: 85,
      warning: true,
    }),
    sport({
      sport: 'hockey',
      usedToday: 3,
      providerUsedToday: null,
      remaining: 97,
      percentUsed: 3,
      limitFromProvider: false,
      providerError: 'Contul API-Sports nu este activ (de exemplu, suspendat).',
    }),
  ],
};

describe('API usage page', () => {
  function open() {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    const http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(ApiUsage);
    fixture.detectChanges();
    return { fixture, http, page: fixture.nativeElement as HTMLElement };
  }

  it('shows used and remaining requests per sport for today and the last 7 days', () => {
    const { fixture, http, page } = open();
    http.expectOne('/api/admin/api-usage').flush(REPORT);
    fixture.detectChanges();

    const football = page.querySelector('[aria-label="Fotbal"]') as HTMLElement;
    expect(football.querySelector('[data-testid="used"]')?.textContent?.trim()).toBe('12');
    expect(football.querySelector('[data-testid="remaining"]')?.textContent?.trim()).toBe('88');
    expect(football.querySelectorAll('.days li').length).toBe(7);
    expect(football.querySelector('.days li:last-child')?.getAttribute('aria-label')).toBe(
      '14.12: 12 cereri',
    );
  });

  it('warns from 80% and explains when the counts differ or /status is unavailable', () => {
    const { fixture, http, page } = open();
    http.expectOne('/api/admin/api-usage').flush(REPORT);
    fixture.detectChanges();

    const warnings = page.querySelectorAll('.warning');
    expect(warnings.length).toBe(1);
    expect(warnings[0].textContent).toContain('Baschet a folosit 85%');
    expect(page.querySelector('[aria-label="Baschet"]')?.classList).toContain('over');
    expect(page.querySelector('[aria-label="Baschet"] .note')?.textContent).toContain('diferă');
    const hockey = page.querySelector('[aria-label="Hochei"]') as HTMLElement;
    expect(hockey.querySelector('[data-testid="provider"]')?.textContent?.trim()).toBe('—');
    expect(hockey.querySelector('.note')?.textContent).toContain('nu este activ');
    expect(page.querySelector('[aria-label="Fotbal"] .note')).toBeNull();
  });

  it('shows the server message when access is refused', () => {
    const { fixture, http, page } = open();
    http
      .expectOne('/api/admin/api-usage')
      .flush(
        { detail: 'Pagina este disponibilă doar administratorilor.' },
        { status: 403, statusText: 'Forbidden' },
      );
    fixture.detectChanges();
    expect(page.querySelector('[role="alert"]')?.textContent).toContain('doar administratorilor');
  });
});
