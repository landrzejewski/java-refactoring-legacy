import type { Screening } from './Screening.js';

/** Kasa: pierwsza kopia reguł "miejsce istnieje", "miejsce jest wolne", "najwyżej 6 miejsc na klienta". */
export class BoxOffice {
  constructor(private readonly screening: Screening) {}

  reserve(id: string, customer: string, seats: readonly string[]): string {
    for (const seat of seats) {
      if (seat.charCodeAt(0) - 'A'.charCodeAt(0) >= this.screening.seatsPerRow
        || parseInt(seat.substring(1), 10) > this.screening.rows) {
        return `ERROR: no such seat ${seat}`;
      }
      if (this.screening.taken.has(seat)) {
        return `ERROR: seat taken ${seat}`;
      }
    }
    let already = 0;
    for (const reservation of this.screening.reservations) {
      if (reservation.customer === customer) {
        already += reservation.seats.length;
      }
    }
    if (already + seats.length > 6) {
      return 'ERROR: limit 6 seats';
    }
    seats.forEach((seat) => this.screening.taken.add(seat));
    this.screening.reservations.push({ id, screening: this.screening, customer, seats });
    return `${id} ${seats.join(',')}`;
  }
}
