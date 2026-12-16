package pl.training.workshop.m2.s02_coverage;

import pl.training.workshop.shared.Money;

/** Testowany kod produkcyjny (stabilny) z dopisanymi licznikami pokrycia. */
public final class TracedRefundPolicy implements RefundPolicy {
    static final int LINES = 5;
    static final int BRANCHES = 4;
    private static final Money FEE = Money.of("3.00");

    private final Coverage coverage;

    public TracedRefundPolicy(Coverage coverage) {
        this.coverage = coverage;
    }

    @Override
    public Money refund(int hoursBefore, Money paid) {
        coverage.line(1);
        Money refund = paid;
        if (coverage.branch("mniej niż 24 h", hoursBefore < 24)) {
            coverage.line(2);
            refund = paid.percent(50);
        }
        coverage.line(3);
        refund = refund.minus(FEE).max(Money.ZERO);
        if (coverage.branch("po rozpoczęciu", hoursBefore <= 0)) {
            coverage.line(4);
            refund = Money.ZERO;
        }
        coverage.line(5);
        return refund;
    }
}
