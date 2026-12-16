import type { LocalDateTime } from '../../../../shared/time.js';

/** Seans zamiast unknown[]: sam pilnuje, które miejsca istnieją i które są zajęte. */
export class Screening {
  private readonly taken = new Set<string>();

  constructor(
    readonly title: string,
    readonly format: number,
    readonly start: LocalDateTime,
    private readonly rows: number,
    private readonly seatsPerRow: number,
    readonly vipFromRow: number,
  ) {}

  /** Powód, dla którego nie można zająć miejsc, albo undefined, gdy wszystkie są dostępne. */
  refusal(seats: string[]): string | undefined {
    for (const seat of seats) {
      if (this.taken.has(seat)) {
        return `seat taken ${seat}`;
      }
      if (parseInt(seat.substring(1), 10) > this.rows
        || seat.charCodeAt(0) - 'A'.charCodeAt(0) >= this.seatsPerRow) {
        return `no such seat ${seat}`;
      }
    }
    return undefined;
  }

  take(seats: string[]): void {
    seats.forEach((seat) => this.taken.add(seat));
  }

  release(seats: string[]): void {
    seats.forEach((seat) => this.taken.delete(seat));
  }

  freeSeats(): string[] {
    const free: string[] = [];
    for (let row = 1; row <= this.rows; row++) {
      for (let column = 0; column < this.seatsPerRow; column++) {
        const seat = String.fromCharCode('A'.charCodeAt(0) + column) + row;
        if (!this.taken.has(seat)) {
          free.push(seat);
        }
      }
    }
    return free;
  }
}
