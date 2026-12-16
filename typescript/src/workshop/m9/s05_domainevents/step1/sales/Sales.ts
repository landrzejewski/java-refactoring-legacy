import type { EventBus } from '../events/EventBus.js';
import { Booking } from './Booking.js';
import type { TicketsPaid } from './TicketsPaid.js';

/** Sprzedaż ogłasza, że bilety opłacono. Nie wie, kto tego słucha. */
export class Sales {
  private readonly bookings = new Map<string, Booking>();
  private readonly charges: string[] = [];

  constructor(private readonly events: EventBus<TicketsPaid>) {}

  book(email: string, amount: number): string {
    const id = `B${this.bookings.size + 1}`;
    this.bookings.set(id, new Booking(id, email, amount));
    return id;
  }

  pay(bookingId: string): string {
    const booking = this.bookings.get(bookingId)!;
    if (booking.status !== 'NEW') {
      return `ERROR: ${booking.status}`;
    }
    this.charges.push(`${booking.id} ${booking.amount}`);
    this.events.publish({ bookingId: booking.id, email: booking.email, amount: booking.amount });
    booking.status = 'PAID';
    return `PAID ${booking.amount}`;
  }

  status(bookingId: string): string {
    return this.bookings.get(bookingId)!.status;
  }

  cardCharges(): readonly string[] {
    return [...this.charges];
  }
}
