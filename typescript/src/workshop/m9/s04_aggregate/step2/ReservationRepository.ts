import type { Reservation } from './Reservation.js';

export class ReservationRepository {
  private readonly rows = new Map<string, Reservation>();

  find(id: string): Reservation | undefined {
    return this.rows.get(id);
  }

  save(reservation: Reservation): void {
    this.rows.set(reservation.id, reservation);
  }

  delete(id: string): void {
    this.rows.delete(id);
  }
}
