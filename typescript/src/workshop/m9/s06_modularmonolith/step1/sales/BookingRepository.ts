import { LegacyDb } from '../LegacyDb.js';
import type { Booking } from './Booking.js';

/** Dostęp do tabeli rezerwacji we wspólnej bazie LegacyDb. */
export class BookingRepository {
  nextId(): string {
    return 'B' + (LegacyDb.sequence++);
  }

  save(booking: Booking): void {
    LegacyDb.BOOKINGS.set(booking.id, booking);
  }

  /** Zwraca undefined, gdy rezerwacji nie ma - jak LegacyDb.BOOKINGS.get(). */
  find(id: string): Booking | undefined {
    return LegacyDb.BOOKINGS.get(id);
  }

  all(): Iterable<Booking> {
    return LegacyDb.BOOKINGS.values();
  }
}
