import { DOCUMENT } from '@angular/common';
import { RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, effect, inject, signal, untracked } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import {
  catchError,
  EMPTY,
  expand,
  filter,
  finalize,
  fromEvent,
  map,
  of,
  startWith,
  switchMap,
  take,
  tap,
  timer,
} from 'rxjs';

import { FavoriteStar } from '../../components/favorite-star/favorite-star';
import { AuthService } from '../../services/auth.service';
import { SiteSettingsService, settingsError } from '../../services/site-settings.service';
import { Sport, SPORTS } from '../../models/sport';
import { FixturesResponse } from '../../models/fixture';
import { changedLiveScores, nextLiveRefresh } from '../../models/live-schedule';
import { isLiveMatch, MatchStatus, presentFixture } from '../../models/match-presentation';
import {
  emptyMatchFilters,
  MatchFilters,
  MatchFiltersSelection,
} from '../../components/match-filters/match-filters';
import { FixturesService } from '../../services/fixtures.service';
import { HealthService } from '../../services/health.service';
import { SportSelectionService } from '../../services/sport-selection.service';
import { TimezoneService } from '../../services/timezone.service';
import { calendarDateLabel, calendarDayOffset, shiftCalendarDate } from '../../models/zoned-date';

interface ScheduleState {
  loading: boolean;
  error: string | null;
  data: FixturesResponse | null;
  availableDate?: string;
}

interface ScheduleMatch {
  id: number;
  homeLogo?: string | null;
  awayLogo?: string | null;
  homeTeam: string;
  awayTeam: string;
  homeMark: string;
  awayMark: string;
  homeScore: number | null;
  awayScore: number | null;
  time: string;
  status: MatchStatus;
}

interface ScheduleCompetition {
  id?: number;
  season?: string | null;
  logo?: string | null;
  name: string;
  country: string;
  round: string | null;
  matches: ScheduleMatch[];
}

@Component({
  selector: 'app-home',
  imports: [FavoriteStar, MatchFilters, RouterLink],
  templateUrl: './home.html',
  styleUrl: './home.scss',
})
export class Home {
  private readonly filterState = signal<MatchFiltersSelection>(emptyMatchFilters());
  protected readonly filters = this.filterState.asReadonly();
  private filterSport = '';
  private readonly reload = signal(0);
  private readonly fixturesService = inject(FixturesService);
  private readonly document = inject(DOCUMENT);
  private highlightTimeout: ReturnType<typeof setTimeout> | undefined;
  protected readonly changedScores = signal<ReadonlySet<number>>(new Set());
  private readonly sportSelection = inject(SportSelectionService);
  protected readonly timezone = inject(TimezoneService);
  private readonly today = this.timezone.today;
  private readonly selectedDateState = signal<string | null>(null);
  protected readonly selectedDate = computed(() => {
    const selected = this.selectedDateState();
    return selected && Math.abs(calendarDayOffset(selected, this.today())) <= 7
      ? selected
      : this.today();
  });
  protected readonly selectedSport = this.sportSelection.selectedSport;
  protected readonly selectedSportLabel = computed(
    () => SPORTS.find((sport) => sport.id === this.selectedSport())?.label ?? 'Fotbal',
  );
  protected readonly selectedDayOffset = computed(() =>
    calendarDayOffset(this.selectedDate(), this.today()),
  );
  protected readonly dateOptions = [-3, -2, -1, 0, 1, 2, 3];
  protected readonly minDate = computed(() => shiftCalendarDate(this.today(), -7));
  protected readonly maxDate = computed(() => shiftCalendarDate(this.today(), 7));
  protected readonly dateInputValue = this.selectedDate;
  protected readonly selectedDateLabel = computed(() =>
    calendarDateLabel(this.selectedDate(), {
      weekday: 'long',
      day: 'numeric',
      month: 'long',
    }),
  );
  private readonly request = computed(() => ({
    sport: this.selectedSport(),
    date: this.dateInputValue(),
    timezone: this.timezone.timeZone(),
    attempt: this.reload(),
  }));
  protected readonly schedule = toSignal(
    toObservable(this.request).pipe(
      switchMap(({ sport, date, timezone }) =>
        this.fixturesService.getFixtures(date, timezone, sport).pipe(
          expand((previous) => {
            const delay = nextLiveRefresh(previous, sport, Date.now());
            if (delay === null) return EMPTY;
            return timer(delay).pipe(
              switchMap(() =>
                this.document.hidden
                  ? fromEvent(this.document, 'visibilitychange').pipe(
                      filter(() => !this.document.hidden),
                      take(1),
                    )
                  : of(null),
              ),
              switchMap(() => this.fixturesService.getFixtures(date, timezone, sport, true)),
              tap((data) => this.highlightScores(changedLiveScores(previous, data, sport))),
              catchError(() => of({ ...previous, stale: true })),
            );
          }),
          map((data): ScheduleState => ({ loading: false, error: null, data })),
          startWith<ScheduleState>({ loading: true, error: null, data: null }),
          catchError((error: HttpErrorResponse) =>
            of<ScheduleState>({
              loading: false,
              error:
                typeof error.error?.detail === 'string'
                  ? error.error.detail
                  : 'Programul meciurilor nu este disponibil momentan. Încercați din nou mai târziu.',
              data: null,
              availableDate: this.nearestAvailableDate(date, error.error),
            }),
          ),
          finalize(() => this.highlightScores([])),
        ),
      ),
    ),
    { initialValue: { loading: true, error: null, data: null } as ScheduleState },
  );

  private highlightScores(ids: number[]): void {
    clearTimeout(this.highlightTimeout);
    this.changedScores.set(new Set(ids));
    if (ids.length > 0) {
      this.highlightTimeout = setTimeout(() => this.changedScores.set(new Set()), 5_000);
    }
  }
  protected readonly allCompetitions = computed(() =>
    (this.schedule().data?.competitions ?? [])
      .filter((competition) => competition.matches.length > 0)
      .map((competition) => ({ ...competition, country: competition.country || 'Internațional' })),
  );
  protected readonly competitions = computed<ScheduleCompetition[]>(() => {
    const filters = this.filters();
    return this.allCompetitions()
      .filter((competition) => !filters.country || competition.country === filters.country)
      .filter(
        (competition) =>
          filters.competitionIds.length === 0 || filters.competitionIds.includes(competition.id),
      )
      .map((competition) => ({
        ...competition,
        matches: competition.matches
          .filter((match) => !filters.liveOnly || isLiveMatch(match.status, this.selectedSport()))
          .map((match) => presentFixture(match, this.selectedSport(), this.timezone.timeZone())),
      }))
      .filter((competition) => competition.matches.length > 0)
      .map((competition, index) => ({
        competition,
        index,
        rank: competition.id ? this.site.popularRank(this.selectedSport(), competition.id) : -1,
      }))
      .sort((a, b) => {
        if (a.rank >= 0 && b.rank >= 0) return a.rank - b.rank;
        if (a.rank >= 0) return -1;
        if (b.rank >= 0) return 1;
        return a.index - b.index;
      })
      .map(({ competition }) => competition);
  });
  protected readonly site = inject(SiteSettingsService);
  protected readonly isAdmin = inject(AuthService).isAdmin;
  protected readonly popularError = signal<string | null>(null);

  protected togglePopular(competition: { id?: number; name: string }): void {
    if (!competition.id) return;
    const sport = this.selectedSport();
    const request = this.site.isPopular(sport, competition.id)
      ? this.site.removePopular(sport, competition.id)
      : this.site.addPopular(sport, competition.id, competition.name);
    this.popularError.set(null);
    request.subscribe({ error: (error) => this.popularError.set(settingsError(error)) });
  }
  protected readonly totalMatches = computed(() =>
    this.allCompetitions().reduce((total, competition) => total + competition.matches.length, 0),
  );
  protected readonly visibleMatches = computed(() =>
    this.competitions().reduce((total, competition) => total + competition.matches.length, 0),
  );

  constructor() {
    effect(() => {
      const sport = this.selectedSport();
      const schedule = this.schedule();
      const competitions = this.allCompetitions();
      untracked(() => {
        if (this.filterSport !== sport) {
          this.filterSport = sport;
          this.filterState.set(emptyMatchFilters());
        }
        if (schedule.loading || schedule.error || !schedule.data) return;
        const previous = this.filterState();
        const country = competitions.some((competition) => competition.country === previous.country)
          ? previous.country
          : '';
        const validIds = new Set(
          competitions
            .filter((competition) => !country || competition.country === country)
            .map((competition) => competition.id),
        );
        const competitionIds =
          country === previous.country
            ? previous.competitionIds.filter((id) => validIds.has(id))
            : [];
        if (
          country !== previous.country ||
          competitionIds.length !== previous.competitionIds.length
        ) {
          this.filterState.set({ ...previous, country, competitionIds });
        }
      });
    });
  }

  protected updateFilters(selection: MatchFiltersSelection): void {
    this.filterState.set(selection);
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

  protected chooseDay(offset: number): void {
    this.selectedDateState.set(offset === 0 ? null : shiftCalendarDate(this.today(), offset));
  }

  protected retry(): void {
    this.reload.update((attempt) => attempt + 1);
  }

  private nearestAvailableDate(
    selected: string,
    error: { availableFrom?: unknown; availableTo?: unknown } | null,
  ): string | undefined {
    const from = error?.availableFrom;
    const to = error?.availableTo;
    if (
      typeof from !== 'string' || typeof to !== 'string' ||
      !/^\d{4}-\d{2}-\d{2}$/.test(from) || !/^\d{4}-\d{2}-\d{2}$/.test(to) ||
      from > to || (selected >= from && selected <= to)
    ) return undefined;

    const first = from > this.minDate() ? from : this.minDate();
    const last = to < this.maxDate() ? to : this.maxDate();
    if (first > last) return undefined;
    const nearest = selected < first ? first : last;
    try {
      return shiftCalendarDate(nearest, 0) === nearest ? nearest : undefined;
    } catch {
      return undefined;
    }
  }

  protected chooseAvailableDate(date: string): void {
    this.selectedDateState.set(date === this.today() ? null : date);
  }

  protected availableDateLabel(date: string): string {
    return calendarDateLabel(date, { day: 'numeric', month: 'long' });
  }

  protected openCalendar(input: HTMLInputElement): void {
    input.focus();
    try {
      input.showPicker?.();
    } catch {
      // Keep the visible date input focused when the native picker cannot be opened.
    }
  }

  protected hideBrokenImage(event: Event): void {
    (event.target as HTMLImageElement).hidden = true;
  }

  protected onDateChange(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    if (!/^\d{4}-\d{2}-\d{2}$/.test(value)) return;
    try {
      const offset = calendarDayOffset(value, this.today());
      if (shiftCalendarDate(value, 0) === value && offset >= -7 && offset <= 7) {
        this.selectedDateState.set(value === this.today() ? null : value);
      }
    } catch {
      // Ignore incomplete or invalid date input.
    }
  }

  protected dayLabel(offset: number): string {
    if (offset === 0) {
      return 'Azi';
    }
    if (offset === -1) {
      return 'Ieri';
    }
    if (offset === 1) {
      return 'Mâine';
    }

    return calendarDateLabel(shiftCalendarDate(this.today(), offset), {
      weekday: 'short',
      day: 'numeric',
    });
  }

  protected statusLabel(status: MatchStatus): string {
    if (status === 'live') {
      return 'LIVE';
    }
    return {
      scheduled: 'PROGRAMAT',
      finished: 'FINAL',
      postponed: 'AMÂNAT',
      cancelled: 'ANULAT',
      interrupted: 'ÎNTRERUPT',
      unknown: 'NECUNOSCUT',
    }[status];
  }
}
