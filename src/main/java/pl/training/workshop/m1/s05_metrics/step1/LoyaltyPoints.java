package pl.training.workshop.m1.s05_metrics.step1;

import java.math.BigDecimal;

import pl.training.workshop.m1.s05_metrics.LoyaltyRule;
import pl.training.workshop.m1.s05_metrics.Order;
import pl.training.workshop.m1.s05_metrics.OrderLine;

/**
 * Krok 1: klauzula strażnicza w pętli zamiast dwóch zagnieżdżonych {@code if}. Warunek odwrócony
 * prawem De Morgana: {@code !(promoted && !free)} to {@code !promoted || free}.
 *
 * <pre>
 * V(G) = 6 bez zmian: decyzje są te same (|| to też decyzja), więc testów ścieżek bazowych jest tyle samo
 * złożoność poznawcza = 1 + 1 + 1 + 2 + 1 = 6   (if w pętli +2, sekwencja || +1; continue nie dodaje)
 * </pre>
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
            if (!line.isPromoted() || line.isFree()) {              // decyzje 4 i 5      +2, +1 za ||
                continue;
            }
            points++;
        }
        return points;
    }
}
