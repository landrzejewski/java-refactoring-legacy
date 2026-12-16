import { ProcessedEvents } from '../events/ProcessedEvents.js';
import type { TicketsPaid } from '../sales/TicketsPaid.js';

/** Odbiorca idempotentny: klient nie dostanie dwóch takich samych maili. */
export class Notifications {
  private readonly sent: string[] = [];
  private readonly processed = new ProcessedEvents();

  on(event: TicketsPaid): void {
    if (this.processed.contains(event.bookingId)) {
      return;
    }
    this.sent.push(`${event.email}: bilety ${event.bookingId}`);
    this.processed.add(event.bookingId);
  }

  mails(): readonly string[] {
    return [...this.sent];
  }
}
