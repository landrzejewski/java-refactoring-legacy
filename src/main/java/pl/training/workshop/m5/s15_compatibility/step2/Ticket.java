package pl.training.workshop.m5.s15_compatibility.step2;

import pl.training.workshop.shared.Money;
import pl.training.workshop.m5.s15_compatibility.Column;

/**
 * Krok 2 sceny s15: Pull Up Method dla {@code price()} razem z adnotacją.
 *
 * Co się zmieniło: ciała {@code price()} w podklasach były różne, więc najpierw wydzieliliśmy procent
 * zniżki do {@code discountPercent()} (Extract Method), a potem przenieśliśmy jedno {@code price()} tutaj
 * jako {@code final}. {@code discountPercent()} jest abstrakcyjne.
 *
 * Co widzą klienci: stare wywołania {@code StudentTicket.price()} dalej działają, bo JVM szuka metody
 * także w nadklasach (zgodność binarna). Ale {@code getDeclaredMethods()} na podklasie już tej metody
 * nie widzi, więc eksporter ze start zgubiłby kolumnę (zgodność refleksyjna złamana).
 */
public abstract class Ticket {
    private final String title;
    private final Money basePrice;

    protected Ticket(String title, Money basePrice) {
        this.title = title;
        this.basePrice = basePrice;
    }

    public String title() {
        return title;
    }

    public Money basePrice() {
        return basePrice;
    }

    @Column("cena")
    // przeniesione w kroku 2 z podklas razem z @Column; typ deklarujący to teraz Ticket
    public final Money price() {
        return basePrice.minus(basePrice.percent(discountPercent()));
    }

    protected abstract int discountPercent();
}
