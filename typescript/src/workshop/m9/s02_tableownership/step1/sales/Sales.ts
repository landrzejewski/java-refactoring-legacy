import type { Database } from '../../Database.js';
import type { Loyalty } from '../loyalty/Loyalty.js';

/** Jedyny moduł, który zmienia tabelę bookings. */
export class Sales {
  constructor(private readonly database: Database, private readonly loyalty: Loyalty) {}

  book(email: string, amount: number): string {
    const bookings = this.database.table('bookings');
    const id = `B${bookings.size + 1}`;
    bookings.findOrCreate(id).set('email', email).set('amount', amount).set('status', 'NEW');
    return id;
  }

  pay(bookingId: string): string {
    const booking = this.database.table('bookings').find(bookingId)!;
    if (booking.text('status') !== 'NEW') {
      return `ERROR: ${booking.text('status')}`;
    }
    booking.set('status', 'PAID');
    this.loyalty.award(booking.text('email'), booking.number('amount'));
    return `PAID ${booking.number('amount')}`;
  }

  payWithPoints(bookingId: string): string {
    const booking = this.database.table('bookings').find(bookingId)!;
    if (booking.text('status') !== 'NEW') {
      return `ERROR: ${booking.text('status')}`;
    }
    if (!this.loyalty.spendForFreeTicket(booking.text('email'))) {
      return 'ERROR: not enough points';
    }
    booking.set('amount', 0).set('status', 'PAID');
    return 'PAID WITH POINTS';
  }
}
