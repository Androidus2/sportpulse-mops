import { MatchDetailsResponse } from './fixture';
import { matchCalendar } from './match-calendar';

const now = new Date('2026-12-14T12:00:00Z');
const data: MatchDetailsResponse = {
  sport: 'football',
  competition: 'Liga, Grupa; A',
  country: null,
  round: null,
  venue: null,
  referee: null,
  halftimeHome: null,
  halftimeAway: null,
  stale: false,
  updatedAt: now.toISOString(),
  match: {
    id: 42,
    homeTeam: 'Știința',
    awayTeam: 'Oaspeți',
    homeLogo: null,
    awayLogo: null,
    kickoff: '2026-12-14T23:30:00+02:00',
    status: 'NS',
    homeScore: null,
    awayScore: null,
    elapsed: null,
  },
};

describe('match calendar', () => {
  it('exports UTC timestamps with the correct duration for each sport', () => {
    const ends = { football: '233000', basketball: '234500', hockey: '000000' };
    for (const sport of ['football', 'basketball', 'hockey'] as const) {
      const contents = matchCalendar({ ...data, sport }, now)!;
      expect(contents).toContain('DTSTART:20261214T213000Z\r\n');
      expect(contents).toContain(
        `DTEND:202612${sport === 'hockey' ? '15' : '14'}T${ends[sport]}Z\r\n`,
      );
      expect(contents).toContain(`UID:${sport}-42@`);
      expect(contents).toContain('SUMMARY:Știința vs Oaspeți');
    }
  });

  it('escapes special characters and folds by UTF-8 bytes', () => {
    const competition = 'Grupa, A; ' + 'Ș'.repeat(60) + '\nRunda 1';
    const contents = matchCalendar({ ...data, competition }, now)!;
    expect(
      contents.split('\r\n').every((line) => new TextEncoder().encode(line).length <= 75),
    ).toBe(true);
    expect(contents.replaceAll('\r\n ', '')).toContain(
      'Grupa\\, A\\; ' + 'Ș'.repeat(60) + '\\nRunda 1',
    );
  });

  it('skips matches without a confirmed future kickoff', () => {
    for (const status of ['FT', 'TBD', 'PST', 'CANC', '1H']) {
      expect(matchCalendar({ ...data, match: { ...data.match, status } }, now)).toBeNull();
    }
    expect(matchCalendar({ ...data, match: { ...data.match, kickoff: null } }, now)).toBeNull();
    expect(
      matchCalendar({ ...data, match: { ...data.match, kickoff: now.toISOString() } }, now),
    ).toBeNull();
  });
});
