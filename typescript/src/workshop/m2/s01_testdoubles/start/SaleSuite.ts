import { Money } from '../../../shared/Money.js';
import { Checks } from '../Checks.js';
import type { TicketSaleFactory } from '../TicketSale.js';

/**
 * Start: wszyscy współpracownicy są mockami, a test sprawdza dokładną listę wywołań. Powtarza więc
 * implementację linia po linii, ale nie patrzy na żadną kwotę.
 */
export class SaleSuite {
  run(factory: TicketSaleFactory): readonly string[] {
    const checks = new Checks();
    const calls: string[] = [];
    const sale = factory(
      {
        priceOf: () => {
          calls.push('priceOf');
          return Money.of('40.00');
        },
      },
      {
        charge: () => {
          calls.push('charge');
          return 'AUTH-7';
        },
      },
      {
        save: () => {
          calls.push('save');
          return 'S1';
        },
      },
      {
        send: () => {
          calls.push('send');
        },
      },
    );

    sale.sell('DIUNA', 2, '4111', 'anna@kino.pl');

    checks.equal('kolejność wywołań', ['priceOf', 'charge', 'save', 'send'], calls);
    return checks.failures();
  }
}
