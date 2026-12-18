package pl.training.workshop.m2.s06_coverage_mutation;

import java.math.BigDecimal;
import java.util.List;

/**
 * Ręcznie napisane mutanty kodu start - to, co PIT robi automatycznie (slajd 2.6, „Testy mutacyjne”).
 * Każdy różni się od oryginału jedną zmianą opisaną w nazwie.
 */
final class RefundMutants {
    static final BigDecimal HALF = new BigDecimal("0.5");
    static final BigDecimal FEE = new BigDecimal("10.00");

    record Mutant(String change, RefundRules rules) {
    }

    private RefundMutants() {
    }

    /** Mutanty zmieniające zachowanie - każdy powinien zostać zabity. */
    static final List<Mutant> NON_EQUIVALENT = List.of(
            new Mutant("> 14 zamienione na >= 14", (days, paid) -> {
                BigDecimal refund = paid;
                if (days >= 14) { refund = paid.multiply(HALF); }
                refund = refund.subtract(FEE).max(BigDecimal.ZERO);
                if (days > 30) { refund = BigDecimal.ZERO; }
                return refund;
            }),
            new Mutant("subtract zamienione na add (- na +)", (days, paid) -> {
                BigDecimal refund = paid;
                if (days > 14) { refund = paid.multiply(HALF); }
                refund = refund.add(FEE).max(BigDecimal.ZERO);
                if (days > 30) { refund = BigDecimal.ZERO; }
                return refund;
            }),
            new Mutant("usunięte max(ZERO)", (days, paid) -> {
                BigDecimal refund = paid;
                if (days > 14) { refund = paid.multiply(HALF); }
                refund = refund.subtract(FEE);
                if (days > 30) { refund = BigDecimal.ZERO; }
                return refund;
            }),
            new Mutant("> 30 zamienione na >= 30", (days, paid) -> {
                BigDecimal refund = paid;
                if (days > 14) { refund = paid.multiply(HALF); }
                refund = refund.subtract(FEE).max(BigDecimal.ZERO);
                if (days >= 30) { refund = BigDecimal.ZERO; }
                return refund;
            }));

    /**
     * Mutant równoważny: dla liczb całkowitych {@code days > 30} i {@code days >= 31} to ten sam warunek.
     * Żaden test go nie zabije. Narzędzie (np. PIT) pokazuje każdego ocalałego mutanta tak samo - czy jest
     * równoważny, ocenia się ręcznie.
     */
    static final Mutant EQUIVALENT = new Mutant("> 30 zamienione na >= 31 (równoważny)", (days, paid) -> {
        BigDecimal refund = paid;
        if (days > 14) { refund = paid.multiply(HALF); }
        refund = refund.subtract(FEE).max(BigDecimal.ZERO);
        if (days >= 31) { refund = BigDecimal.ZERO; }
        return refund;
    });
}
