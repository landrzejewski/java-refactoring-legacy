import type { Screening } from './Screening.js';

/** Sklep internetowy: druga kopia tych samych reguł, zapisana trochę inaczej. */
export class WebShop {
  constructor(private readonly screening: Screening) {}

  reserve(id: string, customer: string, seats: readonly string[]): string {
    for (const seat of seats) {
      const exists = seat.charCodeAt(0) < 'A'.charCodeAt(0) + this.screening.seatsPerRow
        && parseInt(seat.substring(1), 10) <= this.screening.rows;
      if (!exists) {
        // miejsca dodane przed chwilą trzeba ręcznie wycofać
        seats.slice(0, seats.indexOf(seat)).forEach((added) => this.screening.taken.delete(added));
        return `ERROR: no such seat ${seat}`;
      }
      if (this.screening.taken.has(seat)) {
        seats.slice(0, seats.indexOf(seat)).forEach((added) => this.screening.taken.delete(added));
        return `ERROR: seat taken ${seat}`;
      }
      this.screening.taken.add(seat);
    }
    const already = this.screening.reservations
      .filter((reservation) => reservation.customer === customer)
      .reduce((sum, reservation) => sum + reservation.seats.length, 0);
    if (already + seats.length > 6) {
      seats.forEach((seat) => this.screening.taken.delete(seat));
      return 'ERROR: limit 6 seats';
    }
    this.screening.reservations.push({ id, screening: this.screening, customer, seats });
    return `${id} ${seats.join(',')}`;
  }
}
