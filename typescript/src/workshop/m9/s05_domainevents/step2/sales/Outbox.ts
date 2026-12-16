import type { TicketsPaid } from './TicketsPaid.js';

/**
 * Skrzynka nadawcza: tabela w tej samej bazie co rezerwacje. Wpis powstaje w tej samej transakcji,
 * co zmiana statusu, więc nie da się zapisać jednego bez drugiego.
 */
export class Outbox {
  private readonly pending: TicketsPaid[] = [];

  /** Tylko dla sprzedaży (w Javie metoda pakietowa). */
  add(event: TicketsPaid): void {
    this.pending.push(event);
  }

  /** Najstarsze niedostarczone zdarzenie albo undefined. */
  next(): TicketsPaid | undefined {
    return this.pending[0];
  }

  markDelivered(event: TicketsPaid): void {
    const index = this.pending.indexOf(event);
    if (index >= 0) {
      this.pending.splice(index, 1);
    }
  }
}
