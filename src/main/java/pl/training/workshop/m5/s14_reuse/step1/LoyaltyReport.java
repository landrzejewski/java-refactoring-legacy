package pl.training.workshop.m5.s14_reuse.step1;

/**
 * Krok 1 sceny s14: bez zmian.
 */
public final class LoyaltyReport {
    public String line(LoyaltyAccount account) {
        return account.owner() + ": " + account.points() + " pkt";
    }
}
