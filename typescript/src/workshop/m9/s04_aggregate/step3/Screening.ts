import { ReservationRefused } from './ReservationRefused.js';

/** Agregat seansu: pamięta tylko to, czego wymagają jego niezmienniki, czyli kto zajmuje które miejsce. */
export class Screening {
  private static readonly ROWS = 3;
  private static readonly SEATS_PER_ROW = 4;
  private static readonly LIMIT_PER_CUSTOMER = 6;

  private readonly occupied: Map<string, string>;

  /** @param version wersja, którą odczytano z bazy. Repozytorium porówna ją przy zapisie. */
  constructor(readonly id: string, customerBySeat: ReadonlyMap<string, string>, readonly version: number) {
    this.occupied = new Map(customerBySeat);
  }

  occupy(customer: string, seats: readonly string[]): void {
    for (const seat of seats) {
      if (!Screening.exists(seat)) {
        throw new ReservationRefused(`no such seat ${seat}`);
      }
      if (this.occupied.has(seat)) {
        throw new ReservationRefused(`seat taken ${seat}`);
      }
    }
    const already = [...this.occupied.values()].filter((owner) => owner === customer).length;
    if (already + seats.length > Screening.LIMIT_PER_CUSTOMER) {
      throw new ReservationRefused(`limit ${Screening.LIMIT_PER_CUSTOMER} seats`);
    }
    seats.forEach((seat) => this.occupied.set(seat, customer));
  }

  release(seats: readonly string[]): void {
    seats.forEach((seat) => this.occupied.delete(seat));
  }

  customerBySeat(): ReadonlyMap<string, string> {
    return new Map(this.occupied);
  }

  takenSeats(): readonly string[] {
    return [...this.occupied.keys()].sort();
  }

  private static exists(seat: string): boolean {
    return seat.charCodeAt(0) - 'A'.charCodeAt(0) < Screening.SEATS_PER_ROW
      && parseInt(seat.substring(1), 10) <= Screening.ROWS;
  }
}
