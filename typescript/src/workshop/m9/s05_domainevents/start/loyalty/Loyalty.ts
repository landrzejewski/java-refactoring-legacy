import type { Faults } from '../../Faults.js';
import type { Sales } from '../sales/Sales.js';

export class Loyalty {
  private readonly pointsByEmail = new Map<string, number>();
  private sales!: Sales;

  constructor(private readonly faults: Faults) {}

  /** Cykl nie pozwala przekazać Sales w konstruktorze, więc trzeba go dopiąć później. */
  connect(sales: Sales): void {
    this.sales = sales;
  }

  awardFor(bookingId: string): void {
    this.faults.checkLoyalty();
    const email = this.sales.emailOf(bookingId);
    this.pointsByEmail.set(email, this.points(email) + Math.trunc(this.sales.amountOf(bookingId) / 10));
  }

  points(email: string): number {
    return this.pointsByEmail.get(email) ?? 0;
  }
}
