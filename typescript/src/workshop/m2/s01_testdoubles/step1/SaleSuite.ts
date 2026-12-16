import { Money } from '../../../shared/Money.js';
import { Checks } from '../Checks.js';
import type { PaymentGateway, PriceList } from '../Ports.js';
import type { TicketSaleFactory } from '../TicketSale.js';
import { InMemorySaleRepository } from './InMemorySaleRepository.js';

/**
 * Krok 1: stuby podają dane wejściowe, a fake przechowuje wynik. Test sprawdza, co zostało zapisane,
 * a nie jak kod do tego doszedł. Nie widzi jednak skutków poza repozytorium.
 */
export class SaleSuite {
  run(factory: TicketSaleFactory): readonly string[] {
    const checks = new Checks();
    const priceStub: PriceList = { priceOf: () => Money.of('40.00') };
    const paymentStub: PaymentGateway = { charge: () => 'AUTH-7' };
    const salesFake = new InMemorySaleRepository();
    const sale = factory(priceStub, paymentStub, salesFake, { send: () => {} });

    const saleId = sale.sell('DIUNA', 2, '4111', 'anna@kino.pl');

    checks.equal('zapisana sprzedaż',
      { screeningId: 'DIUNA', tickets: 2, total: Money.of('80.00'), authorization: 'AUTH-7' }, salesFake.find(saleId));
    return checks.failures();
  }
}
