package pl.training.workshop.m5.s14_reuse.step2;

/**
 * Krok 2 sceny s14: raport zależy od roli {@link PointsHolder}.
 *
 * Przyjmuje oba konta bez fałszywego podtypowania. Treść raportu bez zmian.
 */
public final class LoyaltyReport {
    public String line(PointsHolder account) {
        return account.owner() + ": " + account.points() + " pkt";
    }
}
