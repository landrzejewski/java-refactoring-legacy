import type { Loyalty } from '../loyalty/Loyalty.js';
import type { Notifications } from '../notifications/Notifications.js';
import { Booking } from './Booking.js';

/** Sprzedaż zna każdy moduł, który chce wiedzieć o płatności, i czeka, aż wszystkie skończą pracę. */
export class Sales {
  private readonly bookings = new Map<string, Booking>();
  private readonly charges: string[] = [];

  constructor(private readonly loyalty: Loyalty, private readonly notifications: Notifications) {}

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
    this.loyalty.awardFor(bookingId);
    this.notifications.ticketsPaid(booking.email, booking.id);
    booking.status = 'PAID';
    return `PAID ${booking.amount}`;
  }

  status(bookingId: string): string {
    return this.bookings.get(bookingId)!.status;
  }

  /** Potrzebne programowi lojalnościowemu: stąd zależność w obie strony. */
  emailOf(bookingId: string): string {
    return this.bookings.get(bookingId)!.email;
  }

  amountOf(bookingId: string): number {
    return this.bookings.get(bookingId)!.amount;
  }

  cardCharges(): readonly string[] {
    return [...this.charges];
  }
}
