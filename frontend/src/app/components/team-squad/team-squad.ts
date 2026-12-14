import { Component, computed, inject, input, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { catchError, map, of, startWith, switchMap } from 'rxjs';

import { problemMessage, SquadResponse } from '../../models/player';
import { Sport } from '../../models/sport';
import { PlayersService } from '../../services/players.service';
import { TimezoneService } from '../../services/timezone.service';

interface SquadState {
  loading: boolean;
  error: string | null;
  data: SquadResponse | null;
}

@Component({
  selector: 'app-team-squad',
  imports: [RouterLink],
  templateUrl: './team-squad.html',
  styleUrl: './team-squad.scss',
})
export class TeamSquad {
  readonly sport = input.required<Sport>();
  readonly teamId = input.required<number>();
  private readonly players = inject(PlayersService);
  private readonly reload = signal(0);
  protected readonly timezone = inject(TimezoneService);

  private readonly request = computed(() => ({
    sport: this.sport(),
    teamId: this.teamId(),
    attempt: this.reload(),
  }));
  protected readonly state = toSignal(
    toObservable(this.request).pipe(
      switchMap(({ sport, teamId }) =>
        this.players.getSquad(sport, teamId).pipe(
          map((data): SquadState => ({ loading: false, error: null, data })),
          startWith<SquadState>({ loading: true, error: null, data: null }),
          catchError((error) =>
            of<SquadState>({
              loading: false,
              data: null,
              error: problemMessage(
                error,
                'Lotul echipei nu este disponibil momentan. Încercați din nou mai târziu.',
              ),
            }),
          ),
        ),
      ),
    ),
    { initialValue: { loading: true, error: null, data: null } as SquadState },
  );

  protected retry(): void {
    this.reload.update((attempt) => attempt + 1);
  }

  protected hideBrokenImage(event: Event): void {
    (event.target as HTMLImageElement).hidden = true;
  }
}
