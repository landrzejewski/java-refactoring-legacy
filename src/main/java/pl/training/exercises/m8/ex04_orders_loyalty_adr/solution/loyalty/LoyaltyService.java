package pl.training.exercises.m8.ex04_orders_loyalty_adr.solution.loyalty;

import java.math.BigDecimal;

/** Implementacja opublikowanego interfejsu. */
public class LoyaltyService implements LoyaltyApi {
    private final PointsLedger ledger;
    private final PointsPolicy policy;

    public LoyaltyService(PointsLedger ledger, PointsPolicy policy) {
        this.ledger = ledger;
        this.policy = policy;
    }

    @Override
    public void recordPurchase(String customerId, BigDecimal total) {
        ledger.add(customerId, policy.pointsFor(total));
    }

    @Override
    public int balance(String customerId) {
        return ledger.balance(customerId);
    }
}
