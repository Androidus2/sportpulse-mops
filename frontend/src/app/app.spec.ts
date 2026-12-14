import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { App } from './app';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
  });

  it('should render the navigation', async () => {
    const fixture = TestBed.createComponent(App);
    TestBed.inject(HttpTestingController)
      .expectOne('/api/auth/me')
      .flush({}, { status: 401, statusText: 'Unauthorized' });
    await fixture.whenStable();
    const links = (fixture.nativeElement as HTMLElement).querySelectorAll('header a');
    expect(links.length).toBe(4);
  });

  it('shows the account and a logout button when the session is valid', async () => {
    const fixture = TestBed.createComponent(App);
    TestBed.inject(HttpTestingController).expectOne('/api/auth/me').flush({ email: 'ana@example.com' });
    await fixture.whenStable();
    fixture.detectChanges();
    const header = fixture.nativeElement.querySelector('header') as HTMLElement;
    expect(header.textContent).toContain('ana@example.com');
    expect(header.querySelector('button.auth-link')?.textContent).toContain('Delogare');
    expect(header.querySelector('a[href="/login"]')).toBeNull();
  });

  it('shows the Admin link only to admins', async () => {
    const fixture = TestBed.createComponent(App);
    TestBed.inject(HttpTestingController)
      .expectOne('/api/auth/me')
      .flush({ email: 'boss@example.com', timeZone: 'auto', admin: true });
    await fixture.whenStable();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('header a[href="/admin/content"]')?.textContent).toContain(
      'Admin',
    );
  });

  it('hides a sport an admin has turned off', async () => {
    const fixture = TestBed.createComponent(App);
    const http = TestBed.inject(HttpTestingController);
    http.expectOne('/api/auth/me').flush({}, { status: 401, statusText: 'Unauthorized' });
    http.expectOne('/api/settings').flush({
      sports: [
        { id: 'football', enabled: true },
        { id: 'basketball', enabled: true },
        { id: 'hockey', enabled: false },
      ],
      popularCompetitions: [],
    });
    await fixture.whenStable();
    fixture.detectChanges();
    const pills = [...fixture.nativeElement.querySelectorAll('.sport-btn')].map((node: Element) =>
      node.textContent?.trim(),
    );
    expect(pills.some((text: string) => text.includes('Hochei'))).toBe(false);
    expect(pills.length).toBe(2);
  });
});
