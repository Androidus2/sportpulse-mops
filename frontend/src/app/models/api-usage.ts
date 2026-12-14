import { Sport } from './sport';

export interface DayUsage {
  date: string;
  requests: number;
}

export interface SportUsage {
  sport: Sport;
  dailyLimit: number;
  limitFromProvider: boolean;
  usedToday: number;
  providerUsedToday: number | null;
  remaining: number;
  percentUsed: number;
  warning: boolean;
  providerError: string | null;
  days: DayUsage[];
}

export interface ApiUsageReport {
  sports: SportUsage[];
  warningPercent: number;
  generatedAt: string;
}
