package pl.training.workshop.m5.s14_reuse.start;

/**
 * Stan wyjściowy sceny s14: raport punktów.
 *
 * Potrzebuje tylko właściciela i liczby punktów, a przyjmuje całe {@link LoyaltyAccount}. Konto firmowe
 * przechodzi tu wyłącznie dlatego, że dziedziczy po koncie klienta.
 */
public final class LoyaltyReport {
    public String line(LoyaltyAccount account) {
        return account.owner() + ": " + account.points() + " pkt";
    }
}
