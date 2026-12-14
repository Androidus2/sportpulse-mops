import { Injectable, effect, inject, signal, untracked } from '@angular/core';

import { AUTO_TIME_ZONE } from '../models/auth';
import { AuthService } from './auth.service';
import { TimezoneService, validTimezone } from './timezone.service';

/**
 * Keeps a logged-in user's time zone in their account.
 * At login the account's choice wins; an account without one takes this browser's current choice.
 * Changes made while logged in are saved to the account. Logout keeps the choice in this browser.
 */
@Injectable({ providedIn: 'root' })
export class TimezoneAccountSync {
  private readonly auth = inject(AuthService);
  private readonly timezone = inject(TimezoneService);
  private syncedFor: string | null = null;
  private pending: string | null = null;
  readonly saveFailed = signal(false);

  constructor() {
    effect(() => {
      const user = this.auth.user();
      const local = this.timezone.manualPreference() ?? AUTO_TIME_ZONE;
      untracked(() => {
        if (!user) {
          this.syncedFor = null;
          this.saveFailed.set(false);
          return;
        }
        if (this.syncedFor !== user.email) {
          this.syncedFor = user.email;
          const saved = user.timeZone;
          if (saved && (saved === AUTO_TIME_ZONE || validTimezone(saved))) {
            if (saved !== local)
              this.timezone.selectTimezone(saved === AUTO_TIME_ZONE ? '' : saved);
            return;
          }
          this.save(local);
          return;
        }
        if (user.timeZone !== local) this.save(local);
      });
    });
  }

  private save(value: string): void {
    if (this.pending === value) return;
    this.pending = value;
    this.auth.updateTimeZone(value).subscribe({
      next: () => {
        this.pending = null;
        this.saveFailed.set(false);
      },
      error: () => {
        this.pending = null;
        this.saveFailed.set(true);
      },
    });
  }
}
