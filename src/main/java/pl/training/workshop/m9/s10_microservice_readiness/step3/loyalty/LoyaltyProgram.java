package pl.training.workshop.m9.s10_microservice_readiness.step3.loyalty;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m9.s10_microservice_readiness.AwardResult;
import pl.training.workshop.m9.s10_microservice_readiness.LoyaltyPort;

/**
 * Moduł lojalności w procesie, gotowy do wydzielenia: wąski interfejs (port), własne dane ({@link PointsLedger}),
 * reguła w jednym miejscu: 1 punkt za każde pełne 10 zł.
 */
public class LoyaltyProgram implements LoyaltyPort {
    private static final BigDecimal TEN = BigDecimal.TEN;

    private final PointsLedger ledger = new PointsLedger();

    @Override
    public AwardResult award(String orderId, String customerId, BigDecimal total) {
        int points = quote(customerId, total);
        ledger.add(customerId, points);
        return AwardResult.awarded(points);
    }

    @Override
    public int quote(String customerId, BigDecimal total) {
        return total.divide(TEN, 0, RoundingMode.DOWN).intValue();
    }

    public int balance(String customerId) {
        return ledger.balance(customerId);
    }
}
