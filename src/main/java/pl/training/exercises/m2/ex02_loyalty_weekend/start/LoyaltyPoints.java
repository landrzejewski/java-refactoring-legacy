package pl.training.exercises.m2.ex02_loyalty_weekend.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import pl.training.exercises.m2.ex02_loyalty_weekend.Loyalty;

/**
 * Start: reguła punktów z ShopManager - 1 pkt za każde pełne 10 zł, 11 listopada potrójnie, stały klient
 * podwójnie. Wymaganie: w weekend (sobota, niedziela) punkty podwójne. Przeprowadź je przez pełny cykl
 * dwóch kapeluszy (README).
 */
public class LoyaltyPoints implements Loyalty {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public LoyaltyPoints() {
    }

    @Override
    public int pointsFor(BigDecimal amount, LocalDate d, boolean reg) {
        int p = amount.divide(BigDecimal.TEN, 0, RoundingMode.DOWN).intValue();
        if (d.getMonthValue() == 11 && d.getDayOfMonth() == 11) {
            p = p * 3;
        }
        if (reg) {
            p = p * 2;
        }
        return p;
    }
}
