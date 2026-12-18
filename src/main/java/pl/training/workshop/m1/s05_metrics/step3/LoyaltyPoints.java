package pl.training.workshop.m1.s05_metrics.step3;

import java.math.BigDecimal;

import pl.training.workshop.m1.s05_metrics.LoyaltyRule;
import pl.training.workshop.m1.s05_metrics.Order;
import pl.training.workshop.m1.s05_metrics.OrderLine;

/**
 * Krok 3: Decompose Conditional - warunek dostał nazwę z języka biznesu: „pozycja zarabia premię”.
 *
 * <pre>
 * loyaltyPoints: V(G) = 4, poznawcza = 3
 * pointsForLine: V(G) = 2, poznawcza = 1
 * earnsBonus:    V(G) = 2, poznawcza = 1
 * </pre>
 * Najwyższa złożoność poznawcza pojedynczej metody spadła z 8 do 3. V(G) metody publicznej z 6 do 4,
 * ale ścieżek bazowych całego wyliczenia nadal jest 6 - testy kontraktu się nie zmieniają.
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
        return earnsBonus(line) ? 1 : 0;                             // decyzja 1          +1
    }

    /** Pozycja zarabia punkt premii, gdy jest objęta promocją i nie jest gratisem. */
    private boolean earnsBonus(OrderLine line) {
        return line.isPromoted() && !line.isFree();                  // decyzja 1 (&&)     +1
    }
}
