package pl.training.exercises.m5.ex06_premium_customer.solution;

import pl.training.exercises.m5.ex06_premium_customer.CustomerView;
import pl.training.exercises.m5.ex06_premium_customer.Tier;

/**
 * Rozwiązanie: jedna klasa klienta. Jedyna różnica po dawnej {@code PremiumCustomer} - poziom - jest zapisana
 * w metodzie fabrykującej.
 */
public final class Customer implements CustomerView {
    private final String id;
    private final String name;
    private final Tier tier;

    private Customer(String id, String name, Tier tier) {
        this.id = id;
        this.name = name;
        this.tier = tier;
    }

    public static Customer standard(String id, String name) {
        return new Customer(id, name, Tier.STANDARD);
    }

    public static Customer premium(String id, String name) {
        return new Customer(id, name, Tier.PREMIUM);
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public Tier tier() {
        return tier;
    }
}
