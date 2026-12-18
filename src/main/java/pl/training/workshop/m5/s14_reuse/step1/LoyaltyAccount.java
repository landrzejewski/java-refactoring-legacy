package pl.training.workshop.m5.s14_reuse.step1;

import pl.training.workshop.shared.Money;

/**
 * Krok 1 sceny s14: konto deleguje arytmetykę punktów do {@link PointsLedger}.
 *
 * Co się zmieniło: pole {@code points} zastąpił {@code ledger}, a metody przekazują do niego wywołania.
 * Co bez zmian: publiczne API i zachowanie, dlatego {@code CorporateAccount} i {@code LoyaltyReport}
 * nie wymagają zmian. Dziedziczenie konta firmowego jeszcze zostaje.
 */
public class LoyaltyAccount {
    private final String owner;
    private final PointsLedger ledger = new PointsLedger();

    public LoyaltyAccount(String owner) {
        this.owner = owner;
    }

    public void earn(Money paidForTickets) {
        ledger.earn(paidForTickets);
    }

    public boolean redeemFreeTicket() {
        // zmienione w kroku 1: reguła "100 pkt = bilet" zostaje w koncie, arytmetyka w ledger
        return ledger.spend(100);
    }

    public String owner() {
        return owner;
    }

    public int points() {
        return ledger.points();
    }
}
