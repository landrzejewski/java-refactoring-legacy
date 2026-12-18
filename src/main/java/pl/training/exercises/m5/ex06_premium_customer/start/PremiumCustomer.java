package pl.training.exercises.m5.ex06_premium_customer.start;

import pl.training.exercises.m5.ex06_premium_customer.Tier;

/** Klient premium. Cała treść klasy to ustawienie poziomu. */
public class PremiumCustomer extends Customer {
    public PremiumCustomer(String id, String name) {
        super(id, name, Tier.PREMIUM);
    }
}
