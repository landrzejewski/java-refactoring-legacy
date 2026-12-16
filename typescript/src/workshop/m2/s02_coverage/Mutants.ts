import { Money } from '../../shared/Money.js';
import type { RefundPolicy } from './RefundPolicy.js';

const NO_LIMIT = Money.of('-1000000.00');

/**
 * Mutanty (stabilne): kopie RefundPolicy, każda z jednym celowym błędem. Test, który po takiej zmianie
 * nadal jest zielony, tego fragmentu tak naprawdę nie sprawdza. W projekcie robi to za nas np. Stryker.
 */
export class Mutants {
  private constructor() {}

  static all(): ReadonlyMap<string, RefundPolicy> {
    return new Map([
      ['pełny zwrot dopiero od 25 h', policy(25, 0, 50, '3.00', Money.ZERO)],
      ['zwrot także w chwili rozpoczęcia', policy(24, -1, 50, '3.00', Money.ZERO)],
      ['40% zamiast 50%', policy(24, 0, 40, '3.00', Money.ZERO)],
      ['bez potrącenia', policy(24, 0, 50, '0.00', Money.ZERO)],
      ['ujemny zwrot', policy(24, 0, 50, '3.00', NO_LIMIT)],
    ]);
  }
}

function policy(fullFrom: number, nothingFrom: number, percent: number, fee: string, minimum: Money): RefundPolicy {
  return {
    refund: (hoursBefore, paid) => {
      if (hoursBefore <= nothingFrom) {
        return Money.ZERO;
      }
      const refund = hoursBefore < fullFrom ? paid.percent(percent) : paid;
      return refund.minus(Money.of(fee)).max(minimum);
    },
  };
}
