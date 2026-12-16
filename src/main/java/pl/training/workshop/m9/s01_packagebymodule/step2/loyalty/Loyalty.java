package pl.training.workshop.m9.s01_packagebymodule.step2.loyalty;

import pl.training.workshop.shared.Money;

/** Publiczne API programu lojalnościowego. Reguła "punkt za każde pełne 10 zł" ma tu jedynego właściciela. */
public final class Loyalty {
    private final LoyaltyRepository points;

    public Loyalty(LoyaltyRepository points) {
        this.points = points;
    }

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
