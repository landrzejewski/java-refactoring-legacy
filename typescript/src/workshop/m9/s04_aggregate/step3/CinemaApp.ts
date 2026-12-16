import type { CinemaApi } from '../CinemaApi.js';
import { ConcurrentChange } from './ConcurrentChange.js';
import { ReservationRefused } from './ReservationRefused.js';
import { ReservationRepository } from './ReservationRepository.js';
import type { Screening } from './Screening.js';
import { ScreeningRepository } from './ScreeningRepository.js';

/**
 * Krok 3 (rozwiązanie): jedna transakcja zmienia jeden agregat. Zapis seansu sprawdza wersję, a gdy ktoś
 * nas wyprzedził, wczytujemy seans ponownie. Dopiero po zajęciu miejsc powstaje osobny agregat Reservation.
 */
export class CinemaApp implements CinemaApi {
  private static readonly SCREENING = 'S1';
  private static readonly MAX_ATTEMPTS = 3;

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
    this.changeScreening(reservation.screeningId, (screening) => screening.release(reservation.seats));
    this.reservations.delete(reservationId);
    return `CANCELLED ${reservationId}`;
  }

  takenSeats(): readonly string[] {
    return this.screenings.find(CinemaApp.SCREENING).takenSeats();
  }

  private reserve(customer: string, seats: readonly string[]): string {
    const id = `R${this.sequence++}`;
    try {
      this.changeScreening(CinemaApp.SCREENING, (screening) => screening.occupy(customer, seats));
    } catch (error) {
      if (error instanceof ReservationRefused) {
        return `ERROR: ${error.message}`;
      }
      throw error;
    }
    this.reservations.save({ id, screeningId: CinemaApp.SCREENING, customer, seats: [...seats] });
    return `${id} ${seats.join(',')}`;
  }

  /** Transakcja na jednym agregacie: odczyt, zmiana, zapis. Po konflikcie decyzja zapada na świeżych danych. */
  private changeScreening(screeningId: string, change: (screening: Screening) => void): void {
    for (let attempt = 1; ; attempt++) {
      const screening = this.screenings.find(screeningId);
      change(screening);
      try {
        this.screenings.save(screening);
        return;
      } catch (error) {
        if (!(error instanceof ConcurrentChange) || attempt === CinemaApp.MAX_ATTEMPTS) {
          throw error;
        }
      }
    }
  }
}
