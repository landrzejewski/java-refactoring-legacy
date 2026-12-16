import type { CinemaApi } from '../CinemaApi.js';
import type { Faults } from '../Faults.js';
import { EventBus } from './events/EventBus.js';
import { OutboxRelay } from './events/OutboxRelay.js';
import { Loyalty } from './loyalty/Loyalty.js';
import { Notifications } from './notifications/Notifications.js';
import { Outbox } from './sales/Outbox.js';
import { Sales } from './sales/Sales.js';
import type { TicketsPaid } from './sales/TicketsPaid.js';

/**
 * Krok 2 (celowa zmiana zachowania): zdarzenia trafiają do skrzynki nadawczej, a odbiorcy dostają je później.
 * Awaria programu lojalnościowego nie psuje już płatności. Ceną są punkty widoczne z opóźnieniem.
 */
export class CinemaApp implements CinemaApi {
  private readonly loyalty: Loyalty;
  private readonly notifications = new Notifications();
  private readonly sales: Sales;
  private readonly relay: OutboxRelay;

  constructor(faults: Faults) {
    this.loyalty = new Loyalty(faults);
    const events = new EventBus<TicketsPaid>();
    events.subscribe((event) => this.loyalty.on(event));
    events.subscribe((event) => this.notifications.on(event));
    const outbox = new Outbox();
    this.sales = new Sales(outbox);
    this.relay = new OutboxRelay(outbox, events, faults);
  }

  book(email: string, amount: number): string {
    return this.sales.book(email, amount);
  }

  pay(bookingId: string): string {
    return this.sales.pay(bookingId);
  }

  deliverEvents(): void {
    this.relay.run();
  }

  status(bookingId: string): string {
    return this.sales.status(bookingId);
  }

  points(email: string): number {
    return this.loyalty.points(email);
  }

  mails(): readonly string[] {
    return this.notifications.mails();
  }

  cardCharges(): readonly string[] {
    return this.sales.cardCharges();
  }
}
