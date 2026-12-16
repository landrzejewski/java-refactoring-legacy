import { Money } from '../../../shared/Money.js';
import { Checks } from '../Checks.js';
import type { RefundPolicy } from '../RefundPolicy.js';

/** Krok 2: raport pokazał niewykonane gałęzie, więc dochodzi przypadek, w którym oba warunki są fałszywe. */
export class RefundSuite {
  run(policy: RefundPolicy): readonly string[] {
    const checks = new Checks();
    checks.equal('po rozpoczęciu seansu nie ma zwrotu',
      Money.of('0.00'), policy.refund(0, Money.of('100.00')));
    checks.equal('dwa dni wcześniej: całość bez 3 zł',
      Money.of('97.00'), policy.refund(48, Money.of('100.00')));
    return checks.failures();
  }
}
