import type { Database } from '../../Database.js';

export class Loyalty {
  private static readonly FREE_TICKET = 10;

  constructor(private readonly database: Database) {}

  points(email: string): number {
    return this.database.table('loyalty_points').findOrCreate(email).number('points');
  }

  payWithPoints(bookingId: string): string {
    const booking = this.database.table('bookings').find(bookingId)!;
    if (booking.text('status') !== 'NEW') {
      return `ERROR: ${booking.text('status')}`;
    }
    const account = this.database.table('loyalty_points').findOrCreate(booking.text('email'));
    if (account.number('points') < Loyalty.FREE_TICKET) {
      return 'ERROR: not enough points';
    }
    account.set('points', account.number('points') - Loyalty.FREE_TICKET);
    // program lojalnościowy sam zmienia kwotę i status cudzej rezerwacji
    booking.set('amount', 0).set('status', 'PAID');
    return 'PAID WITH POINTS';
  }
}
