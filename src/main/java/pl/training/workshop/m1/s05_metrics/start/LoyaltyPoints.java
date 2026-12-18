package pl.training.workshop.m1.s05_metrics.start;

import java.math.BigDecimal;

import pl.training.workshop.m1.s05_metrics.LoyaltyRule;
import pl.training.workshop.m1.s05_metrics.Order;
import pl.training.workshop.m1.s05_metrics.OrderLine;

/**
 * Metoda ze slajdu 1.5 w postaci, w jakiej zwykle spotyka się ją w starym kodzie: warunek
 * {@code isPromoted() && !isFree()} rozpisany na dwa zagnieżdżone {@code if} w pętli.
 *
 * <pre>
 * V(G) = 5 decyzji + 1 = 6           (tyle samo co na slajdzie: && to też decyzja)
 * złożoność poznawcza = 1 + 1 + 1 + 2 + 3 = 8   (zagnieżdżenie kosztuje: for, if w for, if w if w for)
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
            if (line.isPromoted()) {                                 // decyzja 4          +2 (zagnieżdżenie 1)
                if (!line.isFree()) {                                // decyzja 5          +3 (zagnieżdżenie 2)
                    points++;
                }
            }
        }
        return points;
    }
}
