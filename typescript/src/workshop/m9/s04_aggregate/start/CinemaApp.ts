import type { CinemaApi } from '../CinemaApi.js';
import { BoxOffice } from './BoxOffice.js';
import { Screening } from './Screening.js';
import { WebShop } from './WebShop.js';

/** Start: spójności miejsc pilnują trzy klasy (kasa, sklep i anulowanie tutaj), każda po swojemu. */
export class CinemaApp implements CinemaApi {
  private readonly screening = new Screening();
  private readonly office = new BoxOffice(this.screening);
  private readonly webShop = new WebShop(this.screening);
  private sequence = 1;

  boxOffice(customer: string, seats: readonly string[]): string {
    return this.office.reserve(`R${this.sequence++}`, customer, seats);
  }

  web(customer: string, seats: readonly string[]): string {
    return this.webShop.reserve(`R${this.sequence++}`, customer, seats);
  }

  cancel(reservationId: string): string {
    for (const [index, reservation] of this.screening.reservations.entries()) {
      if (reservation.id === reservationId) {
        reservation.seats.forEach((seat) => this.screening.taken.delete(seat));
        this.screening.reservations.splice(index, 1);
        return `CANCELLED ${reservationId}`;
      }
    }
    return `ERROR: no reservation ${reservationId}`;
  }

  takenSeats(): readonly string[] {
    return [...this.screening.taken].sort();
  }
}
