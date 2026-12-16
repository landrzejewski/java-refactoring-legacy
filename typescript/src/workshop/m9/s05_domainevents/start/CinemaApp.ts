import type { CinemaApi } from '../CinemaApi.js';
import type { Faults } from '../Faults.js';
import { Loyalty } from './loyalty/Loyalty.js';
import { Notifications } from './notifications/Notifications.js';
import { Sales } from './sales/Sales.js';

/**
 * Start: płatność wywołuje wprost program lojalnościowy i powiadomienia. Moduły tworzą cykl,
 * a awaria programu lojalnościowego przerywa płatność po obciążeniu karty.
 */
export class CinemaApp implements CinemaApi {
  private readonly loyalty: Loyalty;
  private readonly notifications = new Notifications();
  private readonly sales: Sales;

  constructor(faults: Faults) {
    this.loyalty = new Loyalty(faults);
    this.sales = new Sales(this.loyalty, this.notifications);
    this.loyalty.connect(this.sales);
  }

  book(email: string, amount: number): string {
    return this.sales.book(email, amount);
  }

  pay(bookingId: string): string {
    return this.sales.pay(bookingId);
  }

  deliverEvents(): void {
    // wszystko dzieje się od razu w pay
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
