import { Money } from '../../../shared/Money.js';
import { Checks } from '../Checks.js';
import type { PriceList } from '../Ports.js';
import type { TicketSaleFactory } from '../TicketSale.js';
import { ExpectingPaymentGateway } from './ExpectingPaymentGateway.js';
import { InMemorySaleRepository } from './InMemorySaleRepository.js';
import { RecordingReceiptSender } from './RecordingReceiptSender.js';

/**
 * Krok 3 (rozwiązanie): stub dla ceny, fake dla zapisu, spy dla potwierdzeń i jeden mock dla płatności.
 * Rolę obiektu zastępczego wybieramy osobno dla każdego współpracownika.
 */
export class SaleSuite {
  run(factory: TicketSaleFactory): readonly string[] {
    const checks = new Checks();
    const priceStub: PriceList = { priceOf: () => Money.of('40.00') };
    const paymentMock = new ExpectingPaymentGateway('4111', Money.of('80.00'), checks);
    const salesFake = new InMemorySaleRepository();
    const receiptSpy = new RecordingReceiptSender();
    const sale = factory(priceStub, paymentMock, salesFake, receiptSpy);

    const saleId = sale.sell('DIUNA', 2, '4111', 'anna@kino.pl');

    checks.equal('zapisana sprzedaż',
      { screeningId: 'DIUNA', tickets: 2, total: Money.of('80.00'), authorization: 'AUTH-7' }, salesFake.find(saleId));
    checks.equal('potwierdzenie', ['anna@kino.pl: Sprzedaz S1: 80.00'], receiptSpy.sent());
    paymentMock.verify();
    return checks.failures();
  }
}
