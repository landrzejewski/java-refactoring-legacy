import { Money } from '../../shared/Money.js';
import type { Coverage } from './Coverage.js';
import type { RefundPolicy } from './RefundPolicy.js';

/** Testowany kod produkcyjny (stabilny) z dopisanymi licznikami pokrycia. */
export class TracedRefundPolicy implements RefundPolicy {
  static readonly LINES = 5;
  static readonly BRANCHES = 4;

  private static readonly FEE = Money.of('3.00');

  constructor(private readonly coverage: Coverage) {}

  refund(hoursBefore: number, paid: Money): Money {
    this.coverage.line(1);
    let refund = paid;
    if (this.coverage.branch('mniej niż 24 h', hoursBefore < 24)) {
      this.coverage.line(2);
      refund = paid.percent(50);
    }
    this.coverage.line(3);
    refund = refund.minus(TracedRefundPolicy.FEE).max(Money.ZERO);
    if (this.coverage.branch('po rozpoczęciu', hoursBefore <= 0)) {
      this.coverage.line(4);
      refund = Money.ZERO;
    }
    this.coverage.line(5);
    return refund;
  }
}
