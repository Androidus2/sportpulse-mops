import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, effect, inject, input, signal, untracked } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { Router, RouterLink } from '@angular/router';
import { catchError, map, of, startWith, switchMap } from 'rxjs';

import { FavoriteStar } from '../../components/favorite-star/favorite-star';
import { Sport, SPORTS } from '../../models/sport';
import { HealthService } from '../../services/health.service';
import { SportSelectionService } from '../../services/sport-selection.service';
import { TimezoneService } from '../../services/timezone.service';
import { StandingsResponse, StandingsService } from '../../services/standings.service';

interface StandingsState {
  loading: boolean;
  error: string | null;
  data: StandingsResponse | null;
}

@Component({
  selector: 'app-standings',
  imports: [FavoriteStar, RouterLink],
  templateUrl: './standings.html',
  styleUrl: './standings.scss',
})
export class Standings {
  readonly sport = input<string>();
  readonly league = input<string>();
  readonly season = input<string>();
  protected readonly timezone = inject(TimezoneService);
  private readonly router = inject(Router);
  private readonly sportSelection = inject(SportSelectionService);
  private readonly standingsService = inject(StandingsService);
  private readonly reload = signal(0);
  protected readonly selectedSport = computed(() => {
    const linked = this.sport();
    return SPORTS.find((sport) => sport.id === linked)?.id ?? this.sportSelection.selectedSport();
  });
  protected readonly seasonLabel = computed(
    () => this.season() || (this.selectedSport() === 'basketball' ? '2023-2024' : '2023'),
  );
  protected readonly selectedSportLabel = computed(
    () => SPORTS.find((sport) => sport.id === this.selectedSport())?.label ?? 'Fotbal',
  );

  private readonly request = computed(() => ({
    sport: this.selectedSport(),
    league: this.league(),
    season: this.season(),
    attempt: this.reload(),
  }));
  protected readonly state = toSignal(
    toObservable(this.request).pipe(
      switchMap(({ sport, league, season }) =>
        this.standingsService.getStandings(sport, league, season).pipe(
          map((data): StandingsState => ({ loading: false, error: null, data })),
          startWith<StandingsState>({ loading: true, error: null, data: null }),
          catchError((error: HttpErrorResponse) =>
            of<StandingsState>({
              loading: false,
              data: null,
              error:
                typeof error.error?.detail === 'string'
                  ? error.error.detail
                  : 'Clasamentul nu este disponibil momentan. Încercați din nou mai târziu.',
            }),
          ),
        ),
      ),
    ),
    { initialValue: { loading: true, error: null, data: null } as StandingsState },
  );
  protected readonly standingsData = computed(() => this.state().data?.standings ?? []);

  constructor() {
    effect(() => {
      const linked = SPORTS.find((sport) => sport.id === this.sport())?.id;
      if (linked) untracked(() => this.sportSelection.selectSport(linked));
    });
  }

  protected changeSeason(event: Event, field: HTMLInputElement): void {
    event.preventDefault();
    if (!field.reportValidity()) return;
    void this.router.navigate(['/standings'], {
      queryParams: { sport: this.selectedSport(), league: this.league(), season: field.value },
    });
  }

  protected retry(): void {
    this.reload.update((attempt) => attempt + 1);
  }

  protected readonly backendStatus = toSignal(
    inject(HealthService)
      .getHealth()
      .pipe(
        map((health) => health.status),
        catchError(() => of('indisponibil')),
      ),
    { initialValue: 'se verifică...' },
  );
}
