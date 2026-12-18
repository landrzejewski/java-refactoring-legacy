package pl.training.workshop.m5.s14_reuse.step1;

import java.math.BigDecimal;

import pl.training.workshop.shared.Money;

/**
 * Krok 1 sceny s14: Extract Class (w IntelliJ: Extract Delegate) dla arytmetyki punktów.
 *
 * Współdzielona implementacja, czyli naliczanie i wydawanie punktów, dostała własną klasę. Liczba 100
 * jest argumentem {@code spend(...)}, więc ta klasa nie wie nic o darmowych biletach ani o tym, kto
 * jej używa. Reużycie kodu nie wymaga już dziedziczenia.
 */
public final class PointsLedger {
    private int points;

    public void earn(Money paidForTickets) {
        // 1 punkt za każde pełne 10.00 (część całkowita, bez zaokrąglania w górę)
        points += paidForTickets.amount().divideToIntegralValue(BigDecimal.TEN).intValue();
    }

    public boolean spend(int amount) {
        if (points < amount) {
            return false;
        }
        points -= amount;
        return true;
    }

    public int points() {
        return points;
    }
}
