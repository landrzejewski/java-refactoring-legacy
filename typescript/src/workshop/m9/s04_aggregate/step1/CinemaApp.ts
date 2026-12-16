import type { CinemaApi } from '../CinemaApi.js';
import { ReservationRefused } from './ReservationRefused.js';
import { Screening } from './Screening.js';

/**
 * Krok 1: reguły z kasy, sklepu i anulowania są w jednej klasie Screening (korzeń agregatu).
 * Oba kanały tylko przekazują polecenie i tłumaczą odmowę na komunikat.
 */
export class CinemaApp implements CinemaApi {
  private readonly screening = new Screening();
  private sequence = 1;

  boxOffice(customer: string, seats: readonly string[]): string {
    return this.reserve(customer, seats);
  }

  web(customer: string, seats: readonly string[]): string {
    return this.reserve(customer, seats);
  }

  cancel(reservationId: string): string {
    try {
      this.screening.cancel(reservationId);
      return `CANCELLED ${reservationId}`;
    } catch (error) {
      if (error instanceof ReservationRefused) {
        return `ERROR: ${error.message}`;
      }
      throw error;
    }
  }

  takenSeats(): readonly string[] {
    return this.screening.takenSeats();
  }

  private reserve(customer: string, seats: readonly string[]): string {
    try {
      const reservation = this.screening.reserve(`R${this.sequence++}`, customer, seats);
      return `${reservation.id} ${reservation.seats.join(',')}`;
    } catch (error) {
      if (error instanceof ReservationRefused) {
        return `ERROR: ${error.message}`;
      }
      throw error;
    }
  }
}
