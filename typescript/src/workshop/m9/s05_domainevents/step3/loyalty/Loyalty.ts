import type { Faults } from '../../Faults.js';
import { ProcessedEvents } from '../events/ProcessedEvents.js';
import type { TicketsPaid } from '../sales/TicketsPaid.js';

/** Odbiorca idempotentny: drugie dostarczenie tego samego zdarzenia niczego nie zmienia. */
export class Loyalty {
  private readonly pointsByEmail = new Map<string, number>();
  private readonly processed = new ProcessedEvents();

  constructor(private readonly faults: Faults) {}

  on(event: TicketsPaid): void {
    if (this.processed.contains(event.bookingId)) {
      return;
    }
    this.faults.checkLoyalty();
    this.pointsByEmail.set(event.email, this.points(event.email) + Math.trunc(event.amount / 10));
    this.processed.add(event.bookingId);
  }

  points(email: string): number {
    return this.pointsByEmail.get(email) ?? 0;
  }
}
