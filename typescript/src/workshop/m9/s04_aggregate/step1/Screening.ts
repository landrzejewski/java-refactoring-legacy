import type { Reservation } from './Reservation.js';
import { ReservationRefused } from './ReservationRefused.js';

/**
 * Korzeń agregatu: jedyna droga do zmiany miejsc. Reguły są w jednym miejscu, a metoda reserve
 * albo wykonuje całą zmianę, albo rzuca wyjątek i niczego nie zmienia.
 */
export class Screening {
  private static readonly ROWS = 3;
  private static readonly SEATS_PER_ROW = 4;
  private static readonly LIMIT_PER_CUSTOMER = 6;

  private readonly taken = new Set<string>();
  private readonly reservations: Reservation[] = [];

  reserve(id: string, customer: string, seats: readonly string[]): Reservation {
    for (const seat of seats) {
      if (!Screening.exists(seat)) {
        throw new ReservationRefused(`no such seat ${seat}`);
      }
      if (this.taken.has(seat)) {
        throw new ReservationRefused(`seat taken ${seat}`);
      }
    }
    if (this.seatsOf(customer) + seats.length > Screening.LIMIT_PER_CUSTOMER) {
      throw new ReservationRefused(`limit ${Screening.LIMIT_PER_CUSTOMER} seats`);
    }
    seats.forEach((seat) => this.taken.add(seat));
    const reservation: Reservation = { id, screening: this, customer, seats: [...seats] };
    this.reservations.push(reservation);
    return reservation;
  }

  cancel(reservationId: string): void {
    const index = this.reservations.findIndex((candidate) => candidate.id === reservationId);
    const reservation = this.reservations[index];
    if (reservation === undefined) {
      throw new ReservationRefused(`no reservation ${reservationId}`);
    }
    reservation.seats.forEach((seat) => this.taken.delete(seat));
    this.reservations.splice(index, 1);
  }

  takenSeats(): readonly string[] {
    return [...this.taken].sort();
  }

  private static exists(seat: string): boolean {
    return seat.charCodeAt(0) - 'A'.charCodeAt(0) < Screening.SEATS_PER_ROW
      && parseInt(seat.substring(1), 10) <= Screening.ROWS;
  }

  private seatsOf(customer: string): number {
    return this.reservations
      .filter((reservation) => reservation.customer === customer)
      .reduce((sum, reservation) => sum + reservation.seats.length, 0);
  }
}
