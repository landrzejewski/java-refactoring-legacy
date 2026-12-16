import type { CinemaApi } from '../CinemaApi.js';
import type { Faults } from '../Faults.js';
import { EventBus } from './events/EventBus.js';
import { Loyalty } from './loyalty/Loyalty.js';
import { Notifications } from './notifications/Notifications.js';
import { Sales } from './sales/Sales.js';
import type { TicketsPaid } from './sales/TicketsPaid.js';

/**
 * Krok 1: sprzedaż publikuje zdarzenie TicketsPaid, a odbiorcy się na nie zapisują. Zależność jest odwrócona
 * i cykl znika. Zachowanie, także przy awarii, jest jeszcze takie samo jak w start.
 */
export class CinemaApp implements CinemaApi {
  private readonly loyalty: Loyalty;
  private readonly notifications = new Notifications();
  private readonly sales: Sales;

  constructor(faults: Faults) {
    this.loyalty = new Loyalty(faults);
    const events = new EventBus<TicketsPaid>();
    events.subscribe((event) => this.loyalty.on(event));
    events.subscribe((event) => this.notifications.on(event));
    this.sales = new Sales(events);
  }

  book(email: string, amount: number): string {
    return this.sales.book(email, amount);
  }

  pay(bookingId: string): string {
    return this.sales.pay(bookingId);
  }

  deliverEvents(): void {
    // zdarzenia są dostarczane od razu w pay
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
