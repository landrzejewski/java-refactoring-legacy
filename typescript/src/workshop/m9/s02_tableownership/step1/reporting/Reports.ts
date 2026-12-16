import type { Database } from '../../Database.js';

export class Reports {
  constructor(private readonly database: Database) {}

  revenue(): string {
    let count = 0;
    let sum = 0;
    for (const booking of this.database.table('bookings').all()) {
      if (booking.text('status') === 'PAID') {
        count++;
        sum += booking.number('amount');
      }
    }
    return `${count} paid, revenue ${sum}`;
  }
}
