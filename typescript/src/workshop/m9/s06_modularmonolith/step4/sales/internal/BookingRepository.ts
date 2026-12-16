import type { Booking } from './Booking.js';

/** Właściciel danych o rezerwacjach. */
export class BookingRepository {
  private readonly bookings = new Map<string, Booking>();
  private sequence = 1;

  nextId(): string {
    return `B${this.sequence++}`;
  }

  save(booking: Booking): void {
    this.bookings.set(booking.id, booking);
  }

  /** Rezerwacja albo undefined, gdy jej nie ma. */
  find(id: string): Booking | undefined {
    return this.bookings.get(id);
  }

  all(): Booking[] {
    return [...this.bookings.values()];
  }
}
