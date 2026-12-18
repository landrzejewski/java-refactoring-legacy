package pl.training.workshop.m9.s01_packagebymodule.step3.loyalty;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: jedyna publiczna klasa modułu lojalności. Sama tworzy swoje repozytorium, więc nikt z zewnątrz
 * nie dostaje do niego referencji.
 */
public final class Loyalty {
    private final LoyaltyRepository points = new LoyaltyRepository();

    public int points(String email) {
        return points.find(email);
    }

    /** Nalicza punkty za zakup i zwraca, ile ich przybyło. */
    public int award(String email, Money spent) {
        int earned = spent.amount().intValue() / 10;
        points.save(email, points.find(email) + earned);
        return earned;
    }
}
