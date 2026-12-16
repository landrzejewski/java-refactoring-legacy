import type { CinemaApi } from '../CinemaApi.js';
import { ReservationRefused } from './ReservationRefused.js';
import { ReservationRepository } from './ReservationRepository.js';
import { ScreeningRepository } from './ScreeningRepository.js';

/**
 * Krok 2: jeden graf obiektów rozpada się na dwa małe agregaty połączone identyfikatorem. Każdy ma własne
 * repozytorium. Repozytorium nie wykrywa jednak, że ktoś zmienił seans między odczytem a zapisem.
 */
export class CinemaApp implements CinemaApi {
  private static readonly SCREENING = 'S1';

  private readonly screenings = new ScreeningRepository();
  private readonly reservations = new ReservationRepository();
  private sequence = 1;

  boxOffice(customer: string, seats: readonly string[]): string {
    return this.reserve(customer, seats);
  }

  web(customer: string, seats: readonly string[]): string {
    return this.reserve(customer, seats);
  }

  cancel(reservationId: string): string {
    const reservation = this.reservations.find(reservationId);
    if (reservation === undefined) {
      return `ERROR: no reservation ${reservationId}`;
    }
    const screening = this.screenings.find(reservation.screeningId);
    screening.release(reservation.seats);
    this.screenings.save(screening);
    this.reservations.delete(reservationId);
    return `CANCELLED ${reservationId}`;
  }

  takenSeats(): readonly string[] {
    return this.screenings.find(CinemaApp.SCREENING).takenSeats();
  }

  private reserve(customer: string, seats: readonly string[]): string {
    const id = `R${this.sequence++}`;
    try {
      const screening = this.screenings.find(CinemaApp.SCREENING);
      screening.occupy(customer, seats);
      this.screenings.save(screening);
    } catch (error) {
      if (error instanceof ReservationRefused) {
        return `ERROR: ${error.message}`;
      }
      throw error;
    }
    this.reservations.save({ id, screeningId: CinemaApp.SCREENING, customer, seats: [...seats] });
    return `${id} ${seats.join(',')}`;
  }
}
