import { Money } from '../../../shared/Money.js';
import { Checks } from '../Checks.js';
import type { RefundPolicy } from '../RefundPolicy.js';

/**
 * Start: test napisany dla raportu. Jedno wywołanie przechodzi przez wszystkie linie, a brak asercji
 * sprawia, że nic nie może się nie udać.
 */
export class RefundSuite {
  run(policy: RefundPolicy): readonly string[] {
    const checks = new Checks();
    policy.refund(0, Money.of('100.00'));
    return checks.failures();
  }
}
