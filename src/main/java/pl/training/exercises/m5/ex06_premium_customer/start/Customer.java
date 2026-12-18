package pl.training.exercises.m5.ex06_premium_customer.start;

import pl.training.exercises.m5.ex06_premium_customer.CustomerView;
import pl.training.exercises.m5.ex06_premium_customer.Tier;

/** Klient sklepu. */
public class Customer implements CustomerView {
    private final String id;
    private final String name;
    private final Tier tier;

    public Customer(String id, String name, Tier tier) {
        this.id = id;
        this.name = name;
        this.tier = tier;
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
