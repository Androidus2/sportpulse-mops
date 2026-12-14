import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, computed, effect, inject, signal, untracked } from '@angular/core';
import { Observable, tap } from 'rxjs';

import { SiteSettings } from '../models/settings';
import { Sport, SPORTS } from '../models/sport';
import { SportSelectionService } from './sport-selection.service';

const ALL_ON: SiteSettings = {
  sports: SPORTS.map((sport) => ({ id: sport.id, enabled: true })),
  popularCompetitions: [],
};

/** Sports shown and popular competitions, as set by admins (SCRUM-37). */
@Injectable({ providedIn: 'root' })
export class SiteSettingsService {
  private readonly http = inject(HttpClient);
  private readonly selection = inject(SportSelectionService);
  private readonly state = signal<SiteSettings>(ALL_ON);

  readonly settings = this.state.asReadonly();
  readonly enabledSports = computed(() =>
    SPORTS.filter(
      (sport) => this.state().sports.find((item) => item.id === sport.id)?.enabled ?? true,
    ),
  );

  constructor() {
    effect(() => {
      const enabled = this.enabledSports();
      untracked(() => {
        const selected = this.selection.selectedSport();
        if (enabled.length > 0 && !enabled.some((sport) => sport.id === selected)) {
          this.selection.selectSport(enabled[0].id);
        }
      });
    });
  }

  load(): void {
    this.http.get<SiteSettings>('/api/settings').subscribe({
      next: (settings) => this.state.set(settings),
      error: () => this.state.set(ALL_ON),
    });
  }

  isPopular(sport: Sport, id: number): boolean {
    return this.state().popularCompetitions.some((item) => item.sport === sport && item.id === id);
  }

  /** Position in the admin's popular list, or -1. */
  popularRank(sport: Sport, id: number): number {
    return this.state()
      .popularCompetitions.filter((item) => item.sport === sport)
      .findIndex((item) => item.id === id);
  }

  setSportEnabled(sport: Sport, enabled: boolean): Observable<SiteSettings> {
    return this.apply(this.http.put<SiteSettings>(`/api/admin/sports/${sport}`, { enabled }));
  }

  addPopular(sport: Sport, id: number, name: string): Observable<SiteSettings> {
    return this.apply(this.http.put<SiteSettings>(`/api/admin/popular/${sport}/${id}`, { name }));
  }

  removePopular(sport: Sport, id: number): Observable<SiteSettings> {
    return this.apply(this.http.delete<SiteSettings>(`/api/admin/popular/${sport}/${id}`));
  }

  private apply(request: Observable<SiteSettings>): Observable<SiteSettings> {
    return request.pipe(tap((settings) => this.state.set(settings)));
  }
}

export function settingsError(error: HttpErrorResponse): string {
  return typeof error.error?.detail === 'string'
    ? error.error.detail
    : 'Setarea nu a putut fi salvată. Încercați din nou.';
}
