import { LineupPlayer, pitchRows, seasonLabel } from './player';

function starter(name: string, grid: string | null): LineupPlayer {
  return { id: 1, name, number: 1, position: null, grid };
}

describe('player helpers', () => {
  it('splits the starting XI into rows ordered by row and column', () => {
    const rows = pitchRows([
      starter('C', '2:2'),
      starter('GK', '1:1'),
      starter('B', '2:1'),
      starter('F', '3:1'),
    ]);
    expect(rows?.map((row) => row.map((player) => player.name))).toEqual([
      ['GK'],
      ['B', 'C'],
      ['F'],
    ]);
  });

  it('gives up on the pitch when a starter has no grid', () => {
    expect(pitchRows([starter('GK', '1:1'), starter('X', null)])).toBeNull();
    expect(pitchRows([])).toBeNull();
  });

  it('labels seasons by both years', () => {
    expect(seasonLabel(2024)).toBe('2024/2025');
  });
});
