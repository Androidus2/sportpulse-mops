import { Component, computed, inject, input, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { catchError, map, of, startWith, switchMap } from 'rxjs';

import { LineupPlayer, LineupsResponse, pitchRows, problemMessage } from '../../models/player';
import { Sport } from '../../models/sport';
import { PlayersService } from '../../services/players.service';

interface LineupsState {
  loading: boolean;
  error: string | null;
  data: LineupsResponse | null;
}

@Component({
  selector: 'app-match-lineups',
  imports: [RouterLink],
  templateUrl: './match-lineups.html',
  styleUrl: './match-lineups.scss',
})
export class MatchLineups {
  readonly sport = input.required<Sport>();
  readonly matchId = input.required<number>();
  private readonly players = inject(PlayersService);
  private readonly reload = signal(0);

  private readonly request = computed(() => ({
    sport: this.sport(),
    matchId: this.matchId(),
    attempt: this.reload(),
  }));
  protected readonly state = toSignal(
    toObservable(this.request).pipe(
      switchMap(({ sport, matchId }) =>
        this.players.getLineups(sport, matchId).pipe(
          map((data): LineupsState => ({ loading: false, error: null, data })),
          startWith<LineupsState>({ loading: true, error: null, data: null }),
          catchError((error) =>
            of<LineupsState>({
              loading: false,
              data: null,
              error: problemMessage(
                error,
                'Formațiile nu pot fi încărcate momentan. Încercați din nou mai târziu.',
              ),
            }),
          ),
        ),
      ),
    ),
    { initialValue: { loading: true, error: null, data: null } as LineupsState },
  );

  /** Pitch rows per team, attackers first so the goalkeeper sits at the bottom. */
  protected readonly pitches = computed(
    () => this.state().data?.teams.map((team) => pitchRows(team.startXI)?.reverse() ?? null) ?? [],
  );

  protected surname(player: LineupPlayer): string {
    const parts = player.name.split(' ');
    return parts.length > 1 ? parts.slice(1).join(' ') : player.name;
  }

  protected retry(): void {
    this.reload.update((attempt) => attempt + 1);
  }

  protected hideBrokenImage(event: Event): void {
    (event.target as HTMLImageElement).hidden = true;
  }
}
