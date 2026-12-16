import type { CinemaApi } from '../CinemaApi.js';
import { Database } from '../Database.js';
import { Loyalty } from './loyalty/Loyalty.js';
import { Reports } from './reporting/Reports.js';
import { Sales } from './sales/Sales.js';

/**
 * Krok 2: także odczyt idzie przez właściciela. Raport dostaje od sprzedaży gotowe rekordy PaidBooking,
 * więc nie zna nazw kolumn ani statusów. Każdą tabelę zna już tylko jeden moduł.
 */
export class CinemaApp implements CinemaApi {
  private readonly database = new Database();
  private readonly loyalty = new Loyalty(this.database);
  private readonly sales = new Sales(this.database, this.loyalty);
  private readonly reports = new Reports(this.sales);

  book(email: string, amount: number): string {
    return this.sales.book(email, amount);
  }

  pay(bookingId: string): string {
    return this.sales.pay(bookingId);
  }

  payWithPoints(bookingId: string): string {
    return this.sales.payWithPoints(bookingId);
  }

  points(email: string): number {
    return this.loyalty.points(email);
  }

  revenueReport(): string {
    return this.reports.revenue();
  }
}
