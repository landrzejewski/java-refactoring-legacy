package pl.training.workshop.m5.s01_pullupmethod.start;

import java.util.Objects;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s01: wspólna nadklasa trzech biletów.
 *
 * Co jest nie tak: baza zna tytuł i cenę bazową, ale nie wie nic o cenie końcowej ani o etykiecie.
 * Każda podklasa deklaruje własne {@code price()} i własne {@code label()}, więc trzy teksty opisują
 * jedno zachowanie (etykieta to "tytuł: cena").
 *
 * Dlaczego to boli: zmiana formatu etykiety wymaga zmiany w trzech plikach, a pominięcie jednego
 * sprawi, że bilety zaczną się różnić. Klient nie może wywołać {@code label()} na typie {@code Ticket}.
 *
 * Gdzie patrzeć: porównaj trzy metody {@code label()} w podklasach. Czy robią to samo, choć są napisane
 * inaczej? I czego potrzebuje {@code label()}, czego ta klasa jeszcze nie deklaruje?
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
}
