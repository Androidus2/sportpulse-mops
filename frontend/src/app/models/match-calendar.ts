import { MatchDetailsResponse } from './fixture';
import { Sport } from './sport';

const durationMinutes: Record<Sport, number> = { football: 120, basketball: 135, hockey: 150 };
const encoder = new TextEncoder();

function escapeText(value: string): string {
  return value
    .replace(/\\/g, '\\\\')
    .replace(/\r\n|\r|\n/g, '\\n')
    .replace(/[,;]/g, '\\$&');
}

function calendarTimestamp(value: Date): string {
  return value.toISOString().replace(/[-:]|\.\d{3}/g, '');
}

function foldLine(line: string): string {
  let bytes = 0;
  let folded = '';
  for (const character of line) {
    const size = encoder.encode(character).length;
    if (bytes + size > 75) {
      folded += '\r\n ';
      bytes = 1;
    }
    folded += character;
    bytes += size;
  }
  return folded;
}

export function matchCalendar(data: MatchDetailsResponse, now = new Date()): string | null {
  const { match, sport } = data;
  // TBD has no confirmed kickoff even if the provider sends a placeholder timestamp.
  if (match.status !== 'NS' || !match.kickoff) return null;
  const start = new Date(match.kickoff);
  if (!Number.isFinite(start.getTime()) || start <= now) return null;
  const end = new Date(start.getTime() + durationMinutes[sport] * 60_000);
  return [
    'BEGIN:VCALENDAR',
    'VERSION:2.0',
    'PRODID:-//SportPulse//Match Calendar//RO',
    'BEGIN:VEVENT',
    `UID:${sport}-${match.id}@sportpulse-mops.onrender.com`,
    `DTSTAMP:${calendarTimestamp(now)}`,
    `DTSTART:${calendarTimestamp(start)}`,
    `DTEND:${calendarTimestamp(end)}`,
    `SUMMARY:${escapeText(match.homeTeam + ' vs ' + match.awayTeam)}`,
    `DESCRIPTION:${escapeText('Competiție: ' + (data.competition ?? '—') + '\nDurată estimată.')}`,
    'END:VEVENT',
    'END:VCALENDAR',
    '',
  ]
    .map(foldLine)
    .join('\r\n');
}
