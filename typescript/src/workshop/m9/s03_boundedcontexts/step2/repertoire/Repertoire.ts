import type { ScreeningRow } from '../../ScreeningRow.js';
import { ScreeningTable } from '../../ScreeningTable.js';
import { ProgrammeEntry } from './ProgrammeEntry.js';

export class Repertoire {
  poster(screeningId: string): string {
    return entry(ScreeningTable.find(screeningId)).poster();
  }
}

function entry(row: ScreeningRow): ProgrammeEntry {
  return new ProgrammeEntry(row.title, row.hall, row.format, row.special);
}
