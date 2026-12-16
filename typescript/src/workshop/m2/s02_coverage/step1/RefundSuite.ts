import { Money } from '../../../shared/Money.js';
import { Checks } from '../Checks.js';
import type { RefundPolicy } from '../RefundPolicy.js';

/** Krok 1: to samo wywołanie z asercją. Pokrycie się nie zmienia, ale test zaczyna cokolwiek sprawdzać. */
export class RefundSuite {
  run(policy: RefundPolicy): readonly string[] {
    const checks = new Checks();
    checks.equal('po rozpoczęciu seansu nie ma zwrotu',
      Money.of('0.00'), policy.refund(0, Money.of('100.00')));
    return checks.failures();
  }
}
