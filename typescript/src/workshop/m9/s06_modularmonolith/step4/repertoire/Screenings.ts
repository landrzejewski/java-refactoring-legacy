import type { LocalDateTime } from '../../../../shared/time.js';
import type { ScreeningInfo } from './ScreeningInfo.js';
import { Screening } from './internal/Screening.js';

/** Publiczne API repertuaru. Klasa Screening z mutowalnym stanem nie wychodzi poza ten moduł. */
export class Screenings {
  private readonly screenings = new Map<string, Screening>();

  add(id: string, title: string, format: number,
    start: LocalDateTime, rows: number, seatsPerRow: number, vipFromRow: number): void {
    this.screenings.set(id, new Screening(title, format, start, rows, seatsPerRow, vipFromRow));
  }

  /** Opis seansu albo undefined, gdy go nie ma. */
  find(screeningId: string): ScreeningInfo | undefined {
    return this.screenings.get(screeningId)?.info();
  }

  refusal(screeningId: string, seats: string[]): string | undefined {
    return this.screenings.get(screeningId)!.refusal(seats);
  }

  takeSeats(screeningId: string, seats: string[]): void {
    this.screenings.get(screeningId)!.take(seats);
  }

  releaseSeats(screeningId: string, seats: string[]): void {
    this.screenings.get(screeningId)!.release(seats);
  }

  freeSeats(screeningId: string): string[] {
    return this.screenings.get(screeningId)!.freeSeats();
  }
}
