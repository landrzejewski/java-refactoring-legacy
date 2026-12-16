import type { Database } from '../../Database.js';

export class Sales {
  constructor(private readonly database: Database) {}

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
    // sprzedaż zna regułę naliczania punktów i pisze do tabeli programu lojalnościowego
    const account = this.database.table('loyalty_points').findOrCreate(booking.text('email'));
    account.set('points', account.number('points') + Math.trunc(booking.number('amount') / 10));
    return `PAID ${booking.number('amount')}`;
  }
}
