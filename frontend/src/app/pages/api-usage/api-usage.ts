import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { catchError, map, of, startWith, switchMap } from 'rxjs';

import { AdminTabs } from '../../components/admin-tabs/admin-tabs';
import { ApiUsageReport, DayUsage, SportUsage } from '../../models/api-usage';
import { SPORTS } from '../../models/sport';
import { AdminService } from '../../services/admin.service';
import { TimezoneService } from '../../services/timezone.service';

interface UsageState {
  loading: boolean;
  error: string | null;
  data: ApiUsageReport | null;
}

@Component({
  selector: 'app-api-usage',
  imports: [AdminTabs],
  templateUrl: './api-usage.html',
  styleUrl: './api-usage.scss',
})
export class ApiUsage {
  private readonly admin = inject(AdminService);
  protected readonly timezone = inject(TimezoneService);
  private readonly reload = signal(0);

  protected readonly state = toSignal(
    toObservable(this.reload).pipe(
      switchMap(() =>
        this.admin.getApiUsage().pipe(
          map((data): UsageState => ({ loading: false, error: null, data })),
          startWith<UsageState>({ loading: true, error: null, data: null }),
          catchError((error: HttpErrorResponse) =>
            of<UsageState>({
              loading: false,
              data: null,
              error:
                typeof error.error?.detail === 'string'
                  ? error.error.detail
                  : 'Consumul API nu poate fi afișat momentan.',
            }),
          ),
        ),
      ),
    ),
    { initialValue: { loading: true, error: null, data: null } as UsageState },
  );
  protected readonly warnings = computed(
    () => this.state().data?.sports.filter((sport) => sport.warning) ?? [],
  );

  protected sportLabel(sport: SportUsage['sport']): string {
    return SPORTS.find((option) => option.id === sport)?.label ?? sport;
  }

  protected dayLabel(day: DayUsage): string {
    const [, month, date] = day.date.split('-');
    return `${date}.${month}`;
  }

  protected barHeight(day: DayUsage, sport: SportUsage): number {
    return sport.dailyLimit > 0
      ? Math.min(100, Math.round((day.requests * 100) / sport.dailyLimit))
      : 0;
  }

  protected countsDiffer(sport: SportUsage): boolean {
    return sport.providerUsedToday !== null && sport.providerUsedToday !== sport.usedToday;
  }

  protected refresh(): void {
    this.reload.update((value) => value + 1);
  }
}
