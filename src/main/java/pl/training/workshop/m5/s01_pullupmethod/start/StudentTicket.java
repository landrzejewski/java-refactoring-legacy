package pl.training.workshop.m5.s01_pullupmethod.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s01: bilet studencki, 25% zniżki.
 *
 * Etykieta ma ten sam wynik co w {@link StandardTicket}, ale jest zbudowana przez {@code String.format}.
 * IDE nie uzna takich metod za identyczne, choć zachowują się tak samo.
 */
public final class StudentTicket extends Ticket {
    public StudentTicket(String title, Money basePrice) {
        super(title, basePrice);
    }

    public Money price() {
        return basePrice().minus(basePrice().percent(25));
    }

    public String label() {
        // %s woła toString() na Money - porównaj wynik z label() w StandardTicket
        return String.format("%s: %s", title(), price());
    }
}
