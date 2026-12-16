import type { ScreeningRow } from '../../ScreeningRow.js';
import { ScreeningTable } from '../../ScreeningTable.js';
import { ProgrammeEntry } from './ProgrammeEntry.js';
import type { ScreeningDetails } from './ScreeningDetails.js';

/** Właściciel tabeli screenings. Innym modułom oddaje tylko ScreeningDetails. */
export class Repertoire {
  poster(screeningId: string): string {
    return entry(ScreeningTable.find(screeningId)).poster();
  }

  details(screeningId: string): ScreeningDetails {
    const row = ScreeningTable.find(screeningId);
    return {
      title: row.title,
      originalTitle: row.originalTitle,
      format: row.format,
      vipFromRow: row.vipFromRow,
      distributor: row.distributor,
      week: row.week,
      guestVisit: row.special,
    };
  }
}

function entry(row: ScreeningRow): ProgrammeEntry {
  return new ProgrammeEntry(row.title, row.hall, row.format, row.special);
}
