import type { PaidBooking } from '../sales/PaidBooking.js';
import type { Sales } from '../sales/Sales.js';

/** Raport czyta opublikowane dane sprzedaży. Zmiana kolumn w tabeli bookings już go nie zepsuje. */
export class Reports {
  constructor(private readonly sales: Sales) {}

  revenue(): string {
    const paid: readonly PaidBooking[] = this.sales.paidBookings();
    const sum = paid.reduce((total, booking) => total + booking.amount, 0);
    return `${paid.length} paid, revenue ${sum}`;
  }
}
