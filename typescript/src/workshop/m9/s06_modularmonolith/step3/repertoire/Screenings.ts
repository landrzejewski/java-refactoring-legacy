import type { LocalDateTime } from '../../../../shared/time.js';
import { Screening } from './Screening.js';

/** Właściciel danych o seansach. Nikt inny nie ma dostępu do tej mapy. */
export class Screenings {
  private readonly screenings = new Map<string, Screening>();

  add(id: string, title: string, format: number,
    start: LocalDateTime, rows: number, seatsPerRow: number, vipFromRow: number): void {
    this.screenings.set(id, new Screening(title, format, start, rows, seatsPerRow, vipFromRow));
  }

  /** Seans albo undefined, gdy go nie ma. */
  find(screeningId: string): Screening | undefined {
    return this.screenings.get(screeningId);
  }

  freeSeats(screeningId: string): string[] {
    return this.screenings.get(screeningId)!.freeSeats();
  }
}
