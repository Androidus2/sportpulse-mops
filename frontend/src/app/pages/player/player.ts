import { Component, computed, inject, input, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { Router, RouterLink } from '@angular/router';
import { catchError, map, of, scan, startWith, switchMap } from 'rxjs';

import { PlayerResponse, problemMessage, seasonLabel } from '../../models/player';
import { Sport, SPORTS } from '../../models/sport';
import { PlayersService } from '../../services/players.service';
import { TimezoneService } from '../../services/timezone.service';

interface PlayerState {
  playerKey: string;
  loading: boolean;
  error: string | null;
  data: PlayerResponse | null;
}

function validSport(value: string): value is Sport {
  return SPORTS.some((sport) => sport.id === value);
}

function validId(value: string | undefined): number | null {
  if (!value || !/^\d+$/.test(value)) return null;
  const number = Number(value);
  return Number.isSafeInteger(number) && number > 0 ? number : null;
}

@Component({
  selector: 'app-player',
  imports: [RouterLink],
  templateUrl: './player.html',
  styleUrl: './player.scss',
})
export class Player {
  readonly sport = input.required<string>();
  readonly id = input.required<string>();
  /** The ?season= query parameter; absent means the player's latest season. */
  readonly season = input<string | undefined>();
  private readonly players = inject(PlayersService);
  private readonly router = inject(Router);
  private readonly reload = signal(0);
  protected readonly timezone = inject(TimezoneService);
  protected readonly seasonLabel = seasonLabel;

  private readonly request = computed(() => ({
    sport: this.sport(),
    id: this.id(),
    season: this.season(),
    attempt: this.reload(),
  }));

  protected readonly state = toSignal(
    toObservable(this.request).pipe(
      switchMap(({ sport, id, season }) => {
        const playerKey = `${sport}:${id}`;
        const playerId = validId(id);
        const seasonNumber = season === undefined ? null : validId(season);
        if (
          !validSport(sport) ||
          playerId === null ||
          (season !== undefined && seasonNumber === null)
        ) {
          return of<PlayerState>({
            playerKey,
            loading: false,
            error: 'Identificator de jucător sau sezon invalid.',
            data: null,
          });
        }
        return this.players.getPlayer(sport, playerId, seasonNumber).pipe(
          map((data): PlayerState => ({ playerKey, loading: false, error: null, data })),
          startWith<PlayerState>({ playerKey, loading: true, error: null, data: null }),
          catchError((error) =>
            of<PlayerState>({
              playerKey,
              loading: false,
              data: null,
              error:
                error?.status === 404 && typeof error.error?.detail !== 'string'
                  ? 'Jucătorul nu a fost găsit.'
                  : problemMessage(
                      error,
                      'Profilul jucătorului nu este disponibil momentan. Încercați din nou mai târziu.',
                    ),
            }),
          ),
        );
      }),
      // While another season of the same player loads, keep the profile on screen.
      scan(
        (previous: PlayerState | null, next: PlayerState) =>
          next.loading && previous?.data && previous.playerKey === next.playerKey
            ? { ...next, data: previous.data }
            : next,
        null as PlayerState | null,
      ),
      map((state) => state!),
    ),
    { initialValue: { playerKey: '', loading: true, error: null, data: null } as PlayerState },
  );

  protected readonly fullName = computed(() => {
    const data = this.state().data;
    if (!data) return '';
    const full = [data.firstName, data.lastName].filter(Boolean).join(' ');
    return full && full !== data.name ? full : '';
  });

  protected formatDate(value: string | null): string {
    const match = value?.match(/^(\d{4})-(\d{2})-(\d{2})$/);
    return match ? `${match[3]}.${match[2]}.${match[1]}` : (value ?? '—');
  }

  protected selectSeason(value: string): void {
    void this.router.navigate([], {
      queryParams: { season: value },
      queryParamsHandling: 'merge',
    });
  }

  protected retry(): void {
    this.reload.update((attempt) => attempt + 1);
  }

  protected hideBrokenImage(event: Event): void {
    (event.target as HTMLImageElement).hidden = true;
  }
}
