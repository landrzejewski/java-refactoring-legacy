import type { CinemaApi } from '../CinemaApi.js';
import { Database } from '../Database.js';
import { Loyalty } from './loyalty/Loyalty.js';
import { Reports } from './reporting/Reports.js';
import { Sales } from './sales/Sales.js';

/**
 * Start: katalogi są już podzielone na moduły i nie mają między sobą ani jednego importu.
 * Mimo to moduły są mocno sprzężone, bo spotykają się w tabelach wspólnej bazy.
 */
export class CinemaApp implements CinemaApi {
  private readonly database = new Database();
  private readonly sales = new Sales(this.database);
  private readonly loyalty = new Loyalty(this.database);
  private readonly reports = new Reports(this.database);

  book(email: string, amount: number): string {
    return this.sales.book(email, amount);
  }

  pay(bookingId: string): string {
    return this.sales.pay(bookingId);
  }

  payWithPoints(bookingId: string): string {
    return this.loyalty.payWithPoints(bookingId);
  }

  points(email: string): number {
    return this.loyalty.points(email);
  }

  revenueReport(): string {
    return this.reports.revenue();
  }
}
