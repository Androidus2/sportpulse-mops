import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';

import { EMAIL_RULE, PASSWORD_RULE } from '../../models/auth';
import { AuthService } from '../../services/auth.service';

type Mode = 'login' | 'register';

@Component({
  selector: 'app-login',
  templateUrl: './login.html',
  styleUrl: './login.scss',
})
export class Login {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  protected readonly user = this.auth.user;
  protected readonly logoutPending = this.auth.logoutPending;
  protected readonly mode = signal<Mode>(
    this.route.snapshot.queryParamMap.get('mode') === 'register' ? 'register' : 'login',
  );
  protected readonly forFavorites = this.route.snapshot.queryParamMap.get('reason') === 'favorites';
  protected readonly email = signal('');
  protected readonly password = signal('');
  protected readonly submitted = signal(false);
  protected readonly busy = signal(false);
  protected readonly serverError = signal<string | null>(null);

  protected readonly emailError = computed(() =>
    EMAIL_RULE.test(this.email().trim()) ? null : 'Introduceți o adresă de email validă.',
  );
  protected readonly passwordError = computed(() => {
    if (this.mode() === 'login') return this.password() ? null : 'Introduceți parola.';
    return PASSWORD_RULE.test(this.password())
      ? null
      : 'Parola trebuie să aibă cel puțin 8 caractere și cel puțin o cifră.';
  });

  protected setMode(mode: Mode): void {
    this.mode.set(mode);
    this.submitted.set(false);
    this.serverError.set(null);
  }

  protected onInput(field: 'email' | 'password', event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    (field === 'email' ? this.email : this.password).set(value);
    this.serverError.set(null);
  }

  protected submit(event: Event): void {
    event.preventDefault();
    this.submitted.set(true);
    if (this.emailError() || this.passwordError() || this.busy()) return;
    this.busy.set(true);
    this.serverError.set(null);
    const email = this.email().trim();
    const request =
      this.mode() === 'register'
        ? this.auth.register(email, this.password())
        : this.auth.login(email, this.password());
    request.subscribe({
      next: () => {
        this.busy.set(false);
        void this.router.navigateByUrl(this.returnUrl());
      },
      error: (error: HttpErrorResponse) => {
        this.busy.set(false);
        this.serverError.set(
          typeof error.error?.detail === 'string'
            ? error.error.detail
            : 'Serviciul nu este disponibil momentan. Încercați din nou.',
        );
      },
    });
  }

  protected logout(): void {
    this.auth.logout().subscribe(() => void this.router.navigateByUrl('/'));
  }

  private returnUrl(): string {
    const target = this.route.snapshot.queryParamMap.get('returnUrl');
    return target &&
      target.startsWith('/') &&
      !target.startsWith('//') &&
      !target.startsWith('/login')
      ? target
      : '/';
  }
}
