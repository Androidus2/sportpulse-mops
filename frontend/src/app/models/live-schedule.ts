import { FixturesResponse } from './fixture';
import { isLiveMatch } from './match-presentation';
import { Sport } from './sport';

const REFRESH_MS = 50_000;

export function nextLiveRefresh(data: FixturesResponse, sport: Sport, now: number): number | null {
  let next = Infinity;
  for (const competition of data.competitions) {
    for (const match of competition.matches) {
      if (isLiveMatch(match.status, sport)) return REFRESH_MS;
      if (match.status !== 'NS' || !match.kickoff) continue;
      const untilKickoff = Date.parse(match.kickoff) - now;
      if (untilKickoff > -4 * 3_600_000) {
        next = Math.min(next, Math.max(REFRESH_MS, untilKickoff));
      }
    }
  }
  return Number.isFinite(next) ? next : null;
}

export function changedLiveScores(
  previous: FixturesResponse,
  current: FixturesResponse,
  sport: Sport,
): number[] {
  if (current.stale) return [];
  const known = new Map(
    previous.competitions.flatMap((group) => group.matches).map((game) => [game.id, game]),
  );
  return current.competitions
    .flatMap((group) => group.matches)
    .filter((game) => {
      const old = known.get(game.id);
      if (!old || !(isLiveMatch(old.status, sport) || isLiveMatch(game.status, sport)))
        return false;
      return (
        old.homeScore !== null &&
        old.awayScore !== null &&
        game.homeScore !== null &&
        game.awayScore !== null &&
        (old.homeScore !== game.homeScore || old.awayScore !== game.awayScore)
      );
    })
    .map((game) => game.id);
}
