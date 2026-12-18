import { describe, expect, it } from 'vitest';

import { Payment } from '../../../../src/workshop/m6/s09_observer/Payment.js';
import type { PaymentListener } from '../../../../src/workshop/m6/s09_observer/step3/PaymentListener.js';
import { PaymentService } from '../../../../src/workshop/m6/s09_observer/step3/PaymentService.js';
import type { Subscription } from '../../../../src/workshop/m6/s09_observer/step3/Subscription.js';
import { Money } from '../../../../src/workshop/shared/Money.js';

/** Kontrakt subjectu po refaktoryzacji: rejestracje, wyrejestrowanie, rozszerzenie. */
describe('S09SolutionTest', () => {
  const payment = new Payment('R7', 'jan@kino.pl', '600', Money.of('25.00'));

  it('sameListenerSubscribedTwiceIsNotifiedTwice', () => {
    const log: string[] = [];
    const listener: PaymentListener = { onPaid: (event) => log.push(event.reservationId) };
    const service = new PaymentService();
    service.subscribe(listener);
    service.subscribe(listener);
    service.confirm(payment);
    expect(log).toEqual(['R7', 'R7']);
  });

  // Ten sam odbiorca A jest zapisany przed i po B. Zamykamy drugą rejestrację A (dwa razy).
  // Usuwanie "po równości" zdjęłoby pierwszą pasującą rejestrację i dało kolejność B, A.
  it('closingSubscriptionIsIdempotentAndRemovesOnlyItsOwnRegistration', () => {
    const log: string[] = [];
    const a: PaymentListener = { onPaid: () => log.push('A') };
    const b: PaymentListener = { onPaid: () => log.push('B') };
    const service = new PaymentService();
    service.subscribe(a);
    service.subscribe(b);
    const secondA: Subscription = service.subscribe(a);
    secondA.close();
    secondA.close();
    service.confirm(payment);
    expect(log).toEqual(['A', 'B']);
  });

  it('newReceiverIsAnExtensionNotARefactoring', () => {
    const log: string[] = [];
    const service = new PaymentService();
    service.subscribe({ onPaid: (event) => log.push(`push ${event.reservationId}`) });
    service.confirm(payment);
    expect(log).toEqual(['push R7']);
  });
});
