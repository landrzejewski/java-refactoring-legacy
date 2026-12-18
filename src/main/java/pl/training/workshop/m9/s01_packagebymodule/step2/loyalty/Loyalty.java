package pl.training.workshop.m9.s01_packagebymodule.step2.loyalty;

import pl.training.workshop.shared.Money;

/**
 * Krok 2: publiczne API programu lojalnościowego (dawny {@code LoyaltyService}). Reguła „punkt za każde pełne
 * 10 zł” przeszła tu ze sprzedaży (Move Method) i ma jedynego właściciela.
 *
 * <p>Metoda {@code award} mówi, co ma się stać, a nie jak to zapisać: sprzedaż podaje kwotę, a moduł sam decyduje
 * o liczbie punktów i sam je zapisuje.
 */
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
