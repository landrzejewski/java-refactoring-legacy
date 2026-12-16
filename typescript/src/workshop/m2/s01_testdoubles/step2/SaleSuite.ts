import { Money } from '../../../shared/Money.js';
import { Checks } from '../Checks.js';
import type { PaymentGateway, PriceList } from '../Ports.js';
import type { TicketSaleFactory } from '../TicketSale.js';
import { InMemorySaleRepository } from './InMemorySaleRepository.js';
import { RecordingReceiptSender } from './RecordingReceiptSender.js';

/** Krok 2: spy rejestruje potwierdzenia, więc test widzi także skutek, którego nie ma w repozytorium. */
export class SaleSuite {
  run(factory: TicketSaleFactory): readonly string[] {
    const checks = new Checks();
    const priceStub: PriceList = { priceOf: () => Money.of('40.00') };
    const paymentStub: PaymentGateway = { charge: () => 'AUTH-7' };
    const salesFake = new InMemorySaleRepository();
    const receiptSpy = new RecordingReceiptSender();
    const sale = factory(priceStub, paymentStub, salesFake, receiptSpy);

    const saleId = sale.sell('DIUNA', 2, '4111', 'anna@kino.pl');

    checks.equal('zapisana sprzedaż',
      { screeningId: 'DIUNA', tickets: 2, total: Money.of('80.00'), authorization: 'AUTH-7' }, salesFake.find(saleId));
    checks.equal('potwierdzenie', ['anna@kino.pl: Sprzedaz S1: 80.00'], receiptSpy.sent());
    return checks.failures();
  }
}
