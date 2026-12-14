import { Fixture, FixturesResponse } from './fixture';
import { changedLiveScores, nextLiveRefresh } from './live-schedule';

const now = Date.parse('2026-12-14T20:00:00Z');
const game: Fixture = {
  id: 42,
  homeTeam: 'Home',
  awayTeam: 'Away',
  homeLogo: null,
  awayLogo: null,
  homeScore: 0,
  awayScore: 0,
  kickoff: '2026-12-14T19:00:00Z',
  status: '1H',
  elapsed: 33,
};

function snapshot(match: Fixture, stale = false): FixturesResponse {
  return {
    competitions: [
      { id: 1, name: 'League', country: 'World', logo: null, round: null, matches: [match] },
    ],
    stale,
    updatedAt: new Date(now).toISOString(),
  };
}

describe('schedule refresh', () => {
  it('refreshes live games, waits for later kickoff and stops when the game finishes', () => {
    expect(nextLiveRefresh(snapshot(game), 'football', now)).toBe(50_000);
    expect(nextLiveRefresh(snapshot({ ...game, status: 'FT' }), 'football', now)).toBeNull();
    expect(
      nextLiveRefresh(
        snapshot({ ...game, status: 'NS', kickoff: '2026-12-14T21:00:00Z' }),
        'football',
        now,
      ),
    ).toBe(3_600_000);
    expect(nextLiveRefresh(snapshot({ ...game, status: 'P2' }), 'hockey', now)).toBe(50_000);
    expect(nextLiveRefresh(snapshot({ ...game, status: 'Q3' }), 'basketball', now)).toBe(50_000);
  });

  it('highlights changed numeric scores, including the final score, but ignores stale and clock-only updates', () => {
    const previous = snapshot(game);
    const final = snapshot({ ...game, homeScore: 1, status: 'FT' });
    expect(changedLiveScores(previous, final, 'football')).toEqual([42]);
    expect(changedLiveScores(previous, { ...final, stale: true }, 'football')).toEqual([]);
    expect(changedLiveScores(previous, snapshot({ ...game, elapsed: 35 }), 'football')).toEqual([]);
    expect(changedLiveScores(snapshot({ ...game, homeScore: null }), final, 'football')).toEqual(
      [],
    );
  });
});
