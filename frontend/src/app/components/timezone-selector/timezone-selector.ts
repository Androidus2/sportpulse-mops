import { Component, inject } from '@angular/core';

import { AuthService } from '../../services/auth.service';
import { TimezoneAccountSync } from '../../services/timezone-account-sync.service';
import { TimezoneService } from '../../services/timezone.service';

@Component({
  selector: 'app-timezone-selector',
  templateUrl: './timezone-selector.html',
  styleUrl: './timezone-selector.scss',
})
export class TimezoneSelector {
  protected readonly timezone = inject(TimezoneService);
  protected readonly user = inject(AuthService).user;
  protected readonly sync = inject(TimezoneAccountSync);

  protected changeTimezone(event: Event): void {
    this.timezone.selectTimezone((event.target as HTMLSelectElement).value);
  }
}
