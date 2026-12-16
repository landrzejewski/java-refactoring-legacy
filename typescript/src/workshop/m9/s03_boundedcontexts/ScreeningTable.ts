import { IllegalArgumentError } from '../../../shared/errors.js';
import type { ScreeningRow } from './ScreeningRow.js';

/** Wspólna baza sceny (stabilna). */
export class ScreeningTable {
  private static readonly ROWS: ReadonlyMap<string, ScreeningRow> = new Map([
    ['S1', {
      id: 'S1', title: 'Diuna', originalTitle: 'Dune', hall: 'Sala 1', format: 'IMAX', vipFromRow: 10,
      distributor: 'Warner', week: 1, special: false,
    }],
    ['S2', {
      id: 'S2', title: 'Kraina Lodu', originalTitle: 'Frozen', hall: 'Sala 2', format: '3D', vipFromRow: 7,
      distributor: 'Disney', week: 2, special: true,
    }],
    ['S3', {
      id: 'S3', title: 'Amator', originalTitle: undefined, hall: 'Sala 3', format: '2D', vipFromRow: 9,
      distributor: 'Filmoteka', week: 6, special: false,
    }],
  ]);

  private constructor() {}

  static find(id: string): ScreeningRow {
    const row = ScreeningTable.ROWS.get(id);
    if (row === undefined) {
      throw new IllegalArgumentError(`no screening ${id}`);
    }
    return row;
  }
}
