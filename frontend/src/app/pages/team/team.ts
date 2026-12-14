import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, input, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { catchError, map, of, startWith, switchMap } from 'rxjs';

import { FavoriteStar } from '../../components/favorite-star/favorite-star';
import { TeamSquad } from '../../components/team-squad/team-squad';
import { Sport, SPORTS } from '../../models/sport';
import { OUTCOME_LABELS, Outcome, TeamResponse } from '../../models/team';
import { TeamsService } from '../../services/teams.service';
import { TimezoneService } from '../../services/timezone.service';

interface TeamState {
  loading: boolean;
  error: string | null;
  data: TeamResponse | null;
}

function validSport(value: string): value is Sport {
  return SPORTS.some((sport) => sport.id === value);
}

@Component({
  selector: 'app-team',
  imports: [FavoriteStar, RouterLink, TeamSquad],
  templateUrl: './team.html',
  styleUrl: './team.scss',
})
export class Team {
  readonly sport = input.required<string>();
  readonly id = input.required<string>();
  private readonly teams = inject(TeamsService);
  private readonly reload = signal(0);
  protected readonly timezone = inject(TimezoneService);
  protected readonly outcomes = OUTCOME_LABELS;

  private readonly request = computed(() => ({
    sport: this.sport(),
    id: this.id(),
    attempt: this.reload(),
  }));
  protected readonly state = toSignal(
    toObservable(this.request).pipe(
      switchMap(({ sport, id }) => {
        const number = Number(id);
        if (
          !validSport(sport) ||
          !/^\d+$/.test(id) ||
          !Number.isSafeInteger(number) ||
          number <= 0
        ) {
          return of<TeamState>({
            loading: false,
            error: 'Sport sau identificator de echipă invalid.',
            data: null,
          });
        }
        return this.teams.getTeam(sport, number).pipe(
          map((data): TeamState => ({ loading: false, error: null, data })),
          startWith<TeamState>({ loading: true, error: null, data: null }),
          catchError((error: HttpErrorResponse) =>
            of<TeamState>({
              loading: false,
              data: null,
              error:
                error.status === 404
                  ? 'Echipa nu a fost găsită.'
                  : typeof error.error?.detail === 'string'
                    ? error.error.detail
                    : 'Datele echipei nu sunt disponibile momentan. Încercați din nou mai târziu.',
            }),
          ),
        );
      }),
    ),
    { initialValue: { loading: true, error: null, data: null } as TeamState },
  );

  protected readonly sportLabel = computed(
    () => SPORTS.find((sport) => sport.id === this.sport())?.label ?? 'Sport',
  );

  protected outcomeLabel(outcome: Outcome | null): string {
    return outcome ? OUTCOME_LABELS[outcome].long : '';
  }

  protected retry(): void {
    this.reload.update((attempt) => attempt + 1);
  }

  protected hideBrokenImage(event: Event): void {
    (event.target as HTMLImageElement).hidden = true;
  }
}
