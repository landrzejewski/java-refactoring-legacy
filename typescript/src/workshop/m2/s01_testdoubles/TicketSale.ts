import type { PaymentGateway, PriceList, ReceiptSender, SaleRepository } from './Ports.js';

/** Tworzy sprzedaż z podanymi współpracownikami; dzięki temu test może podstawić także wersję z błędem. */
export type TicketSaleFactory = (prices: PriceList, payments: PaymentGateway, sales: SaleRepository,
  receipts: ReceiptSender) => TicketSale;

/** Testowany kod produkcyjny (stabilny): sprzedaż biletów z czterema współpracownikami. */
export class TicketSale {
  constructor(
    protected readonly prices: PriceList,
    protected readonly payments: PaymentGateway,
    protected readonly sales: SaleRepository,
    protected readonly receipts: ReceiptSender,
  ) {}

  sell(screeningId: string, tickets: number, card: string, email: string): string {
    const total = this.prices.priceOf(screeningId).times(tickets);
    const authorization = this.payments.charge(card, total);
    const saleId = this.sales.save({ screeningId, tickets, total, authorization });
    this.receipts.send(email, `Sprzedaz ${saleId}: ${total.toString()}`);
    return saleId;
  }
}
