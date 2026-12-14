import { Sport } from './sport';

export interface SquadPlayer {
  id: number;
  name: string;
  number: number | null;
  age: number | null;
  photo: string | null;
  position: string | null;
}

export interface SquadGroup {
  key: string;
  label: string;
  players: SquadPlayer[];
}

export interface SquadResponse {
  sport: Sport;
  teamId: number;
  groups: SquadGroup[];
  message: string | null;
  updatedAt: string;
  stale: boolean;
}

export interface PlayerStats {
  appearances: number;
  lineups: number;
  minutes: number;
  goals: number;
  assists: number;
  yellowCards: number;
  redCards: number;
}

export interface CompetitionStats {
  competition: string | null;
  competitionLogo: string | null;
  country: string | null;
  teamId: number | null;
  team: string | null;
  teamLogo: string | null;
  stats: PlayerStats;
}

export interface PlayerResponse {
  sport: Sport;
  id: number;
  name: string | null;
  firstName: string | null;
  lastName: string | null;
  age: number | null;
  birthDate: string | null;
  birthPlace: string | null;
  nationality: string | null;
  height: string | null;
  weight: string | null;
  position: string | null;
  photo: string | null;
  seasons: number[];
  season: number;
  totals: PlayerStats | null;
  competitions: CompetitionStats[];
  statsMessage: string | null;
  updatedAt: string;
  stale: boolean;
}

export interface LineupPlayer {
  id: number | null;
  name: string;
  number: number | null;
  position: string | null;
  grid: string | null;
}

export interface TeamLineup {
  teamId: number | null;
  team: string | null;
  logo: string | null;
  formation: string | null;
  coach: { id: number | null; name: string; photo: string | null } | null;
  startXI: LineupPlayer[];
  substitutes: LineupPlayer[];
}

export interface LineupsResponse {
  sport: Sport;
  matchId: number;
  teams: TeamLineup[];
  message: string | null;
  updatedAt: string;
  stale: boolean;
}

/** "2024" → "2024/2025": API-Football names a season by its starting year. */
export function seasonLabel(season: number): string {
  return `${season}/${season + 1}`;
}

/**
 * Splits a starting XI into pitch rows using API-Football's "row:column" grid (row 1 is the goalkeeper).
 * Returns null when any starter has no grid, so the caller can fall back to the plain list.
 */
export function pitchRows(players: LineupPlayer[]): LineupPlayer[][] | null {
  if (players.length === 0 || players.some((player) => !player.grid)) return null;
  const rows = new Map<number, { column: number; player: LineupPlayer }[]>();
  for (const player of players) {
    const [row, column] = player.grid!.split(':').map(Number);
    rows.set(row, [...(rows.get(row) ?? []), { column, player }]);
  }
  return [...rows.entries()]
    .sort(([a], [b]) => a - b)
    .map(([, row]) => row.sort((a, b) => a.column - b.column).map(({ player }) => player));
}

export function problemMessage(error: unknown, fallback: string): string {
  const detail = (error as { error?: { detail?: unknown } })?.error?.detail;
  return typeof detail === 'string' ? detail : fallback;
}
