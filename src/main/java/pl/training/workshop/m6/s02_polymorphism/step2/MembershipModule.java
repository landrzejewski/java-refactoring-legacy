package pl.training.workshop.m6.s02_polymorphism.step2;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.workshop.m6.s02_polymorphism.MembershipCatalog;

/**
 * Punkt wejścia testów: składa mapper i trzy serwisy. Nie zmieniaj sygnatury konstruktora.
 */
public class MembershipModule implements MembershipCatalog {
    private final MembershipMapper mapper = new MembershipMapper();
    private final BillingService billing = new BillingService();
    private final ShippingService shipping = new ShippingService();
    private final LoyaltyService loyalty = new LoyaltyService();

    public MembershipModule() {
    }

    @Override
    public BigDecimal monthlyFee(Map<String, Object> row) {
        return billing.monthlyFee(mapper.fromRow(row));
    }

    @Override
    public BigDecimal freeShippingThreshold(Map<String, Object> row) {
        return shipping.freeShippingThreshold(mapper.fromRow(row));
    }

    @Override
    public int pointsMultiplier(Map<String, Object> row) {
        return loyalty.pointsMultiplier(mapper.fromRow(row));
    }
}
