import { Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { Navbar } from './components/navbar/navbar';
import { TimezoneSelector } from './components/timezone-selector/timezone-selector';
import { AuthService } from './services/auth.service';
import { SiteSettingsService } from './services/site-settings.service';
import { TimezoneAccountSync } from './services/timezone-account-sync.service';

@Component({
  selector: 'app-root',
  imports: [Navbar, RouterOutlet, TimezoneSelector],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  constructor() {
    inject(TimezoneAccountSync);
    inject(SiteSettingsService).load();
    inject(AuthService).ensureLoaded().subscribe();
  }
}
