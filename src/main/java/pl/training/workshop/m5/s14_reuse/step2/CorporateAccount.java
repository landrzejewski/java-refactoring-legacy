package pl.training.workshop.m5.s14_reuse.step2;

import pl.training.workshop.shared.Money;

/**
 * Krok 2 sceny s14 (rozwiązanie): Replace Inheritance with Delegation (Replace Superclass with Delegate).
 *
 * Co się zmieniło: konto firmowe nie jest już {@code LoyaltyAccount}. Ma własny {@link PointsLedger}
 * (wspólna implementacja przez kompozycję) i implementuje {@link PointsHolder} (wspólny kontrakt przez
 * interfejs). {@code redeemFreeTicket()} po prostu nie istnieje, więc nie ma czego blokować wyjątkiem.
 *
 * Koszt: klienci, którzy przyjmowali {@code LoyaltyAccount} i dostawali konto firmowe, przestaną się
 * kompilować. To dobrze: każdego z nich trzeba przejrzeć. Naliczanie punktów bez zmian.
 */
public final class CorporateAccount implements PointsHolder {
    private final String company;
    // zmienione w kroku 2: współpracownik zamiast nadklasy
    private final PointsLedger ledger = new PointsLedger();

    public CorporateAccount(String company) {
        this.company = company;
    }

    public void earn(Money paidForTickets) {
        ledger.earn(paidForTickets);
    }

    @Override
    public String owner() {
        return company;
    }

    @Override
    public int points() {
        return ledger.points();
    }
}
