package pl.training.workshop.m2.s06_coverage_mutation;

import java.math.BigDecimal;
import java.util.Set;
import java.util.TreeSet;

/**
 * Kopia start z licznikami, jakie JaCoCo dodaje do skompilowanego kodu: które instrukcje się wykonały
 * i którą stroną poszedł każdy {@code if}. Pozwala policzyć pokrycie linii i gałęzi bez narzędzia.
 */
final class TracedRefundPolicy implements RefundRules {
    static final int STATEMENTS = 7;
    static final int BRANCHES = 4;
    static final BigDecimal HALF = new BigDecimal("0.5"), FEE = new BigDecimal("10.00");

    final Set<String> statements = new TreeSet<>();
    final Set<String> branches = new TreeSet<>();

    @Override
    public BigDecimal refund(int daysSincePurchase, BigDecimal paid) {
        statements.add("S1 refund = paid");
        BigDecimal refund = paid;
        statements.add("S2 if > 14");
        if (daysSincePurchase > 14) {
            branches.add("if>14 true");
            statements.add("S3 refund = half");
            refund = paid.multiply(HALF);
        } else {
            branches.add("if>14 false");
        }
        statements.add("S4 subtract fee");
        refund = refund.subtract(FEE).max(BigDecimal.ZERO);
        statements.add("S5 if > 30");
        if (daysSincePurchase > 30) {
            branches.add("if>30 true");
            statements.add("S6 refund = 0");
            refund = BigDecimal.ZERO;
        } else {
            branches.add("if>30 false");
        }
        statements.add("S7 return");
        return refund;
    }
}
