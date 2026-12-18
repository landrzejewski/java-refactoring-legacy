package pl.training.workshop.m1.s05_metrics.step2;

import java.math.BigDecimal;

import pl.training.workshop.m1.s05_metrics.LoyaltyRule;
import pl.training.workshop.m1.s05_metrics.Order;
import pl.training.workshop.m1.s05_metrics.OrderLine;

/**
 * Krok 2: Extract Method - punkty za jedną pozycję mają własną metodę.
 *
 * <pre>
 * loyaltyPoints: V(G) = 4, poznawcza = 3
 * pointsForLine: V(G) = 3, poznawcza = 2
 * </pre>
 * Suma V(G) metod (7) jest większa niż przed podziałem (6): każda metoda ma własne „+1”. Liczba zachowań do
 * sprawdzenia przez publiczne {@code loyaltyPoints} się nie zmieniła - wciąż 6 ścieżek bazowych.
 */
public class LoyaltyPoints implements LoyaltyRule {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public LoyaltyPoints() {
    }

    @Override
    public int loyaltyPoints(Order order) {
        int points = 0;
        if (order.total().compareTo(new BigDecimal("100")) > 0) {   // decyzja 1          poznawcza +1
            points++;
        }
        if (order.isOnline()) {                                      // decyzja 2          +1
            points++;
        }
        for (OrderLine line : order.lines()) {                       // decyzja 3          +1
            points += pointsForLine(line);
        }
        return points;
    }

    private int pointsForLine(OrderLine line) {
        if (!line.isPromoted() || line.isFree()) {                   // decyzje 1 i 2      +1, +1 za ||
            return 0;
        }
        return 1;
    }
}
