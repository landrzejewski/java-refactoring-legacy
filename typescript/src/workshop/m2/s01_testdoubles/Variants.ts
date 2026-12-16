import type { PaymentGateway, PriceList, SaleRepository } from './Ports.js';
import { TicketSale, type TicketSaleFactory } from './TicketSale.js';

/** Ten sam wynik i te same skutki. Zmienia się tylko liczba odczytów cennika. */
class PriceReadTwice extends TicketSale {
  override sell(screeningId: string, tickets: number, card: string, email: string): string {
    this.prices.priceOf(screeningId);
    return super.sell(screeningId, tickets, card, email);
  }
}

class WrongTotal extends TicketSale {
  override sell(screeningId: string, tickets: number, card: string, email: string): string {
    return super.sell(screeningId, tickets + 1, card, email);
  }
}

class NoReceipt extends TicketSale {
  constructor(prices: PriceList, payments: PaymentGateway, sales: SaleRepository) {
    super(prices, payments, sales, { send: () => {} });
  }
}

class DoubleCharge extends TicketSale {
  override sell(screeningId: string, tickets: number, card: string, email: string): string {
    const total = this.prices.priceOf(screeningId).times(tickets);
    this.payments.charge(card, total);
    const authorization = this.payments.charge(card, total);
    const saleId = this.sales.save({ screeningId, tickets, total, authorization });
    this.receipts.send(email, `Sprzedaz ${saleId}: ${total.toString()}`);
    return saleId;
  }
}

/**
 * Wersje TicketSale, na których sprawdzamy jakość testów (stabilna część sceny). Dobry zestaw przepuszcza
 * kod poprawny i nieszkodliwą refaktoryzację, a zatrzymuje każdy błąd.
 */
export class Variants {
  private constructor() {}

  static all(): ReadonlyMap<string, TicketSaleFactory> {
    return new Map<string, TicketSaleFactory>([
      ['poprawny kod', (...ports) => new TicketSale(...ports)],
      ['refaktoryzacja: cena czytana dwa razy', (...ports) => new PriceReadTwice(...ports)],
      ['błąd: zła kwota', (...ports) => new WrongTotal(...ports)],
      ['błąd: brak potwierdzenia', (prices, payments, sales) => new NoReceipt(prices, payments, sales)],
      ['błąd: podwójne obciążenie', (...ports) => new DoubleCharge(...ports)],
    ]);
  }
}
