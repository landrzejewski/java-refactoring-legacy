import type { Faults } from '../../Faults.js';
import type { TicketsPaid } from '../sales/TicketsPaid.js';

export class Loyalty {
  private readonly pointsByEmail = new Map<string, number>();

  constructor(private readonly faults: Faults) {}

  on(event: TicketsPaid): void {
    this.faults.checkLoyalty();
    this.pointsByEmail.set(event.email, this.points(event.email) + Math.trunc(event.amount / 10));
  }

  points(email: string): number {
    return this.pointsByEmail.get(email) ?? 0;
  }
}
