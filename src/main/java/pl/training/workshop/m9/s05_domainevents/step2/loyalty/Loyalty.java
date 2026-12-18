package pl.training.workshop.m9.s05_domainevents.step2.loyalty;

import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m9.s05_domainevents.Faults;
import pl.training.workshop.m9.s05_domainevents.step2.sales.TicketsPaid;

/**
 * Krok 2: bez zmian. Nie odróżnia pierwszego dostarczenia od powtórki, więc po awarii procesu dostarczającego
 * nalicza punkty dwa razy (S05FailureTest.step2CountsPointsTwiceAfterRedelivery).
 */
public final class Loyalty {
    private final Map<String, Integer> points = new HashMap<>();
    private final Faults faults;

    public Loyalty(Faults faults) {
        this.faults = faults;
    }

    public void on(TicketsPaid event) {
        faults.checkLoyalty();
        points.merge(event.email(), event.amount() / 10, Integer::sum);
    }

    public int points(String email) {
        return points.getOrDefault(email, 0);
    }
}
