package pl.training.workshop.m5.s01_pullupmethod.step2;

import java.util.Objects;

import pl.training.workshop.shared.Money;

/**
 * Krok 2 sceny s01: Pull Up Method z opcją "Make abstract" dla {@code price()}.
 *
 * Co się zmieniło: baza deklaruje abstrakcyjne {@code price()}. Ciała zostają w podklasach, bo
 * każda liczy cenę inaczej. Baza obiecuje cenę, ale jej nie liczy.
 *
 * Po co: wspólne {@code label()} woła {@code price()}. Dopóki baza nie zna tej metody, etykieta nie
 * może zamieszkać w bazie. Abstrakcyjne {@code price()} to punkt rozszerzenia dla podklas.
 * Zachowanie bez zmian. Następny krok: Pull Up dla samego {@code label()}.
 */
public abstract class Ticket {
    private final String title;
    private final Money basePrice;

    protected Ticket(String title, Money basePrice) {
        this.title = Objects.requireNonNull(title, "title");
        this.basePrice = Objects.requireNonNull(basePrice, "basePrice");
    }

    public String title() {
        return title;
    }

    public Money basePrice() {
        return basePrice;
    }

    // dodane w kroku 2: obietnica ceny, implementacje zostają w podklasach
    public abstract Money price();
}
