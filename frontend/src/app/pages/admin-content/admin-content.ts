import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';

import { AdminTabs } from '../../components/admin-tabs/admin-tabs';
import { Sport, SPORTS } from '../../models/sport';
import { SiteSettingsService, settingsError } from '../../services/site-settings.service';

@Component({
  selector: 'app-admin-content',
  imports: [AdminTabs],
  templateUrl: './admin-content.html',
  styleUrl: './admin-content.scss',
})
export class AdminContent {
  protected readonly site = inject(SiteSettingsService);
  protected readonly sports = SPORTS;
  protected readonly error = signal<string | null>(null);
  protected readonly saved = signal<string | null>(null);
  protected readonly busy = signal(false);

  protected readonly newSport = signal<Sport>('football');
  protected readonly newId = signal('');
  protected readonly newName = signal('');

  protected readonly popular = computed(() => this.site.settings().popularCompetitions);

  protected enabled(sport: Sport): boolean {
    return this.site.settings().sports.find((item) => item.id === sport)?.enabled ?? true;
  }

  protected sportLabel(sport: Sport): string {
    return SPORTS.find((option) => option.id === sport)?.label ?? sport;
  }

  protected toggleSport(sport: Sport, event: Event): void {
    const checkbox = event.target as HTMLInputElement;
    this.run(
      this.site.setSportEnabled(sport, checkbox.checked),
      () => {
        checkbox.checked = this.enabled(sport);
      },
      `${this.sportLabel(sport)}: ${checkbox.checked ? 'activat' : 'dezactivat'}.`,
    );
  }

  protected remove(sport: Sport, id: number, name: string): void {
    this.run(this.site.removePopular(sport, id), undefined, `${name} nu mai este populară.`);
  }

  protected onInput(field: 'id' | 'name' | 'sport', event: Event): void {
    const value = (event.target as HTMLInputElement | HTMLSelectElement).value;
    if (field === 'id') this.newId.set(value);
    else if (field === 'name') this.newName.set(value);
    else this.newSport.set(value as Sport);
  }

  protected add(event: Event): void {
    event.preventDefault();
    const id = Number(this.newId());
    const name = this.newName().trim();
    if (!Number.isSafeInteger(id) || id <= 0 || !name) {
      this.error.set('Introduceți un identificator numeric și un nume.');
      return;
    }
    this.run(
      this.site.addPopular(this.newSport(), id, name),
      undefined,
      `${name} este acum populară.`,
      () => {
        this.newId.set('');
        this.newName.set('');
      },
    );
  }

  private run(
    request: ReturnType<SiteSettingsService['addPopular']>,
    onError?: () => void,
    message?: string,
    onSuccess?: () => void,
  ): void {
    this.busy.set(true);
    this.error.set(null);
    this.saved.set(null);
    request.subscribe({
      next: () => {
        this.busy.set(false);
        this.saved.set(message ?? null);
        onSuccess?.();
      },
      error: (error: HttpErrorResponse) => {
        this.busy.set(false);
        this.error.set(settingsError(error));
        onError?.();
      },
    });
  }
}
