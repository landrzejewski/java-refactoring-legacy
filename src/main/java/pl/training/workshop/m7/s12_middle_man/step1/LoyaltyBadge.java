package pl.training.workshop.m7.s12_middle_man.step1;

/** Oznaczenie klienta na stronie konta. */
public class LoyaltyBadge {
    private final CustomerDirectory directory;

    public LoyaltyBadge(CustomerDirectory directory) {
        this.directory = directory;
    }

    public String badge(long customerId) {
        return directory.orders(customerId) >= 10 ? "STAŁY KLIENT" : "";
    }
}
