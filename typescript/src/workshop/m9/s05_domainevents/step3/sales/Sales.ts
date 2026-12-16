import { Booking } from './Booking.js';
import type { Outbox } from './Outbox.js';

/** Sprzedaż kończy swoją pracę sama: obciąża kartę, zmienia status i zapisuje zdarzenie do wysłania. */
export class Sales {
  private readonly bookings = new Map<string, Booking>();
  private readonly charges: string[] = [];

  constructor(private readonly outbox: Outbox) {}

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
    // te dwa zapisy to jedna transakcja w bazie
    booking.status = 'PAID';
    this.outbox.add({ bookingId: booking.id, email: booking.email, amount: booking.amount });
    return `PAID ${booking.amount}`;
  }

  status(bookingId: string): string {
    return this.bookings.get(bookingId)!.status;
  }

  cardCharges(): readonly string[] {
    return [...this.charges];
  }
}
