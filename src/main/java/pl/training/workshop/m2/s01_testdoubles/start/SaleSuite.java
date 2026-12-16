package pl.training.workshop.m2.s01_testdoubles.start;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m2.s01_testdoubles.Checks;
import pl.training.workshop.m2.s01_testdoubles.TicketSale;
import pl.training.workshop.shared.Money;

/**
 * Start: wszyscy współpracownicy są mockami, a test sprawdza dokładną listę wywołań. Powtarza więc
 * implementację linia po linii, ale nie patrzy na żadną kwotę.
 */
public final class SaleSuite {
    public List<String> run(TicketSale.Factory factory) {
        var checks = new Checks();
        List<String> calls = new ArrayList<>();
        TicketSale sale = factory.create(
                screeningId -> {
                    calls.add("priceOf");
                    return Money.of("40.00");
                },
                (card, amount) -> {
                    calls.add("charge");
                    return "AUTH-7";
                },
                newSale -> {
                    calls.add("save");
                    return "S1";
                },
                (email, text) -> calls.add("send"));

        sale.sell("DIUNA", 2, "4111", "anna@kino.pl");

        checks.equal("kolejność wywołań", List.of("priceOf", "charge", "save", "send"), calls);
        return checks.failures();
    }
}
