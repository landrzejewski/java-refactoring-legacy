import type { CinemaApi } from '../CinemaApi.js';
import { Database } from '../Database.js';
import { Schema } from './Schema.js';
import { Loyalty } from './loyalty/Loyalty.js';
import { Reports } from './reporting/Reports.js';
import { Sales } from './sales/Sales.js';

/**
 * Krok 3 (rozwiązanie): nadal jedna baza, ale każdy moduł dostaje tylko swój schemat. Próba użycia
 * cudzej tabeli kończy się błędem od razu, a nie dopiero na przeglądzie kodu.
 */
export class CinemaApp implements CinemaApi {
  private readonly database = new Database();
  private readonly loyalty = new Loyalty(new Schema(this.database, 'loyalty', 'loyalty_points'));
  private readonly sales = new Sales(new Schema(this.database, 'sales', 'bookings'), this.loyalty);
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
