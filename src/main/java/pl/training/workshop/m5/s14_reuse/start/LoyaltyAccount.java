package pl.training.workshop.m5.s14_reuse.start;

import java.math.BigDecimal;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s14: konto lojalnościowe klienta kina.
 *
 * Reguły: 1 punkt za każde pełne 10.00 zapłacone za bilety, 100 punktów to darmowy bilet 2D.
 * Klasa łączy dwie rzeczy: arytmetykę punktów (naliczanie, wydawanie) i kontrakt konta klienta
 * (wymiana punktów na bilet). Ma podklasę {@link CorporateAccount}, która chce tylko pierwszej z nich.
 */
public class LoyaltyAccount {
    private final String owner;
    private int points;

    public LoyaltyAccount(String owner) {
        this.owner = owner;
    }

    public void earn(Money paidForTickets) {
        points += paidForTickets.amount().divideToIntegralValue(BigDecimal.TEN).intValue();
    }

    public boolean redeemFreeTicket() {
        if (points < 100) {
            return false;
        }
        points -= 100;
        return true;
    }

    public String owner() {
        return owner;
    }

    public int points() {
        return points;
    }
}
