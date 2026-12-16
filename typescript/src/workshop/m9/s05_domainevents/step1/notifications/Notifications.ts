import type { TicketsPaid } from '../sales/TicketsPaid.js';

export class Notifications {
  private readonly sent: string[] = [];

  on(event: TicketsPaid): void {
    this.sent.push(`${event.email}: bilety ${event.bookingId}`);
  }

  mails(): readonly string[] {
    return [...this.sent];
  }
}
