import type { LocalDateTime } from '../../../../shared/time.js';
import { LegacyDb } from '../LegacyDb.js';

/** Repertuar: seanse i wolne miejsca. Seans to nadal tablica unknown[] we wspólnej bazie. */
export class Screenings {
  add(id: string, title: string, format: number,
    start: LocalDateTime, rows: number, seatsPerRow: number, vipFromRow: number): void {
    LegacyDb.SCREENINGS.set(id, [title, format, start, rows,
      seatsPerRow, vipFromRow, new Set<string>()]);
  }

  freeSeats(screeningId: string): string[] {
    const s = LegacyDb.SCREENINGS.get(screeningId)!;
    const free: string[] = [];
    const taken = s[6] as Set<string>;
    for (let r = 1; r <= (s[3] as number); r++) {
      for (let c = 0; c < (s[4] as number); c++) {
        const seat = String.fromCharCode('A'.charCodeAt(0) + c) + r;
        if (!taken.has(seat)) {
          free.push(seat);
        }
      }
    }
    return free;
  }
}
