package pl.training.workshop.m5.s01_pullupmethod.step1;

import pl.training.workshop.shared.Money;

/**
 * Krok 1 sceny s01: ujednolicenie ciała metody (Substitute Algorithm na małą skalę).
 *
 * Co się zmieniło: {@code label()} skleja tekst operatorem {@code +}, dokładnie tak jak w
 * {@link StandardTicket}. Zachowanie bez zmian: {@code String.format("%s")} i {@code +} dają ten sam tekst.
 *
 * Po co: Pull Up Method wymaga identycznych ciał, a IDE porównuje tekst, nie znaczenie.
 * Następny krok: baza musi poznać {@code price()}, bo wspólne {@code label()} z niej korzysta.
 */
public final class StudentTicket extends Ticket {
    public StudentTicket(String title, Money basePrice) {
        super(title, basePrice);
    }

    public Money price() {
        return basePrice().minus(basePrice().percent(25));
    }

    public String label() {
        // zmienione w kroku 1: było String.format("%s: %s", ...)
        return title() + ": " + price();
    }
}
