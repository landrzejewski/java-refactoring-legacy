import type { SalesEvent } from '../sales/SalesEvent.js';

/** Właściciel punktów. Reaguje na zdarzenia sprzedaży, zamiast czekać na jej polecenia. */
export class Loyalty {
  private readonly pointsByEmail = new Map<string, number>();

  on(event: SalesEvent): void {
    switch (event.kind) {
      case 'TicketsPaid':
        this.pointsByEmail.set(event.email, this.points(event.email) + this.pointsFor(event.ticketsSum));
        break;
      case 'BookingCancelled':
        this.takeBack(event.email, this.pointsFor(event.ticketsSum));
        break;
      default:
        // pozostałe zdarzenia nie zmieniają punktów
        break;
    }
  }

  points(email: string): number {
    return this.pointsByEmail.get(email) ?? 0;
  }

  pointsFor(ticketsSum: number): number {
    return Math.trunc(ticketsSum / 10);
  }

  private takeBack(email: string, lost: number): void {
    if (lost > 0) {
      this.pointsByEmail.set(email, Math.max(0, this.points(email) - lost));
    }
  }
}
