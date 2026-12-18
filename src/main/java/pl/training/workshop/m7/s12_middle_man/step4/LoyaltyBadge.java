package pl.training.workshop.m7.s12_middle_man.step4;

import pl.training.workshop.m7.s12_middle_man.CustomerRepository;

/** Oznaczenie klienta na stronie konta. */
public class LoyaltyBadge {
    private final CustomerRepository customers;

    public LoyaltyBadge(CustomerRepository customers) {
        this.customers = customers;
    }

    public String badge(long customerId) {
        return customers.orders(customerId) >= 10 ? "STAŁY KLIENT" : "";
    }
}
