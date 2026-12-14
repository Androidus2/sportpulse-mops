import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';

import { SPORTS } from '../../models/sport';
import { AuthService } from '../../services/auth.service';
import { SiteSettingsService } from '../../services/site-settings.service';
import { SportSelectionService } from '../../services/sport-selection.service';

@Component({
  selector: 'app-navbar',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
  styleUrl: './navbar.scss',
})
export class Navbar {
  private readonly sportSelection = inject(SportSelectionService);
  private readonly router = inject(Router);
  private readonly auth = inject(AuthService);
  protected readonly user = this.auth.user;
  protected readonly logoutPending = this.auth.logoutPending;
  protected readonly logoutError = this.auth.logoutError;
  protected readonly sports = inject(SiteSettingsService).enabledSports;
  protected readonly selectedSport = this.sportSelection.selectedSport;

  protected selectSport(sport: (typeof SPORTS)[number]['id']): void {
    this.sportSelection.selectSport(sport);
    if (this.router.url.startsWith('/matches/')) {
      void this.router.navigate(['/']);
    }
    if (this.router.url.startsWith('/standings?')) {
      void this.router.navigate(['/standings']);
    }
  }

  protected logout(): void {
    this.auth.logout().subscribe(() => void this.router.navigateByUrl('/'));
  }
}
