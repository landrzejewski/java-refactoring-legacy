package pl.training.exercises.m5.ex06_premium_customer.start;

import java.math.BigDecimal;
import java.util.Properties;

import pl.training.exercises.m5.ex06_premium_customer.CustomerView;
import pl.training.exercises.m5.ex06_premium_customer.LoyaltyOperations;
import pl.training.exercises.m5.ex06_premium_customer.Tier;

/** Program lojalnościowy: rejestracja klientów, punkty i koszt dostawy. */
public class LoyaltyProgram implements LoyaltyOperations {
    private final LoyaltyPoints points;
    private final ShippingFeePolicy shipping = new ShippingFeePolicy();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public LoyaltyProgram(Properties loyaltyRules) {
        this.points = new LoyaltyPoints(loyaltyRules);
    }

    @Override
    public CustomerView standard(String id, String name) {
        return new Customer(id, name, Tier.STANDARD);
    }

    @Override
    public CustomerView premium(String id, String name) {
        return new PremiumCustomer(id, name);
    }

    @Override
    public int pointsFor(CustomerView customer, BigDecimal amount) {
        return points.pointsFor((Customer) customer, amount);
    }

    @Override
    public BigDecimal shippingFee(CustomerView customer, BigDecimal orderTotal) {
        return shipping.feeFor((Customer) customer, orderTotal);
    }
}
