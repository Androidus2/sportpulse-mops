import { Sport } from './sport';

export type Outcome = 'W' | 'D' | 'L';

export interface TeamMatch {
  id: number;
  kickoff: string;
  competition: string | null;
  opponentId: number | null;
  opponent: string | null;
  opponentLogo: string | null;
  home: boolean;
  goalsFor: number | null;
  goalsAgainst: number | null;
  outcome: Outcome | null;
  status: string;
}

export interface TeamResponse {
  sport: Sport;
  id: number;
  name: string | null;
  logo: string | null;
  country: string | null;
  founded: number | null;
  venue: string | null;
  venueCity: string | null;
  lastResults: TeamMatch[];
  nextMatches: TeamMatch[];
  resultsError: string | null;
  fixturesError: string | null;
  updatedAt: string;
  stale: boolean;
}

export const OUTCOME_LABELS: Record<Outcome, { short: string; long: string }> = {
  W: { short: 'V', long: 'Victorie' },
  D: { short: 'E', long: 'Egal' },
  L: { short: 'Î', long: 'Înfrângere' },
};
