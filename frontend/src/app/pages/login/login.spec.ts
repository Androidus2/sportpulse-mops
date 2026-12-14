import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { Login } from './login';

@Component({ template: '' })
class Blank {}

describe('Login page', () => {
  let http: HttpTestingController;
  let router: Router;

  async function open(
    url: string,
  ): Promise<{ fixture: ComponentFixture<Login>; page: HTMLElement }> {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([
          { path: 'login', component: Login },
          { path: 'favorites', component: Blank },
          { path: '', component: Blank },
        ]),
      ],
    });
    http = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    await router.navigateByUrl(url);
    const fixture = TestBed.createComponent(Login);
    fixture.detectChanges();
    return { fixture, page: fixture.nativeElement as HTMLElement };
  }

  function type(page: HTMLElement, selector: string, value: string): void {
    const input = page.querySelector(selector) as HTMLInputElement;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  }

  function submit(fixture: ComponentFixture<Login>): void {
    (fixture.nativeElement as HTMLElement)
      .querySelector('form')!
      .dispatchEvent(new Event('submit'));
    fixture.detectChanges();
  }

  afterEach(() => http.verify());

  it('checks the password rule before sending a registration', async () => {
    const { fixture, page } = await open('/login?mode=register');
    type(page, '#auth-email', 'ana@example.com');
    type(page, '#auth-password', 'parolafaracifre');
    submit(fixture);
    expect(page.querySelector('[data-testid="password-error"]')?.textContent).toContain(
      'cel puțin o cifră',
    );
    http.expectNone('/api/auth/register');
  });

  it('rejects an invalid email before sending anything', async () => {
    const { fixture, page } = await open('/login');
    type(page, '#auth-email', 'ana@');
    type(page, '#auth-password', 'parola123');
    submit(fixture);
    expect(page.querySelector('[data-testid="email-error"]')).not.toBeNull();
    http.expectNone('/api/auth/login');
  });

  it('logs in and returns to the page that asked for it', async () => {
    const { fixture, page } = await open('/login?returnUrl=%2Ffavorites');
    type(page, '#auth-email', ' ana@example.com ');
    type(page, '#auth-password', 'parola123');
    submit(fixture);
    const request = http.expectOne('/api/auth/login');
    expect(request.request.body).toEqual({ email: 'ana@example.com', password: 'parola123' });
    request.flush({ email: 'ana@example.com' });
    await fixture.whenStable();
    expect(router.url).toBe('/favorites');
  });

  it('ignores a return address on another site', async () => {
    const { fixture, page } = await open('/login?returnUrl=%2F%2Fevil.example');
    type(page, '#auth-email', 'ana@example.com');
    type(page, '#auth-password', 'parola123');
    submit(fixture);
    http.expectOne('/api/auth/login').flush({ email: 'ana@example.com' });
    await fixture.whenStable();
    expect(router.url).toBe('/');
  });

  it('shows the generic message from the server for wrong credentials', async () => {
    const { fixture, page } = await open('/login');
    type(page, '#auth-email', 'ana@example.com');
    type(page, '#auth-password', 'gresit123');
    submit(fixture);
    http
      .expectOne('/api/auth/login')
      .flush(
        { detail: 'Email sau parolă incorecte.' },
        { status: 401, statusText: 'Unauthorized' },
      );
    fixture.detectChanges();
    expect(page.querySelector('[role="alert"]')?.textContent).toContain(
      'Email sau parolă incorecte.',
    );
    expect(router.url).toBe('/login');
  });

  it('registers and is logged in straight away', async () => {
    const { fixture, page } = await open('/login?mode=register');
    type(page, '#auth-email', 'ana@example.com');
    type(page, '#auth-password', 'parola123');
    submit(fixture);
    http
      .expectOne('/api/auth/register')
      .flush({ email: 'ana@example.com' }, { status: 201, statusText: 'Created' });
    await fixture.whenStable();
    fixture.detectChanges();
    expect(router.url).toBe('/');
  });
});
