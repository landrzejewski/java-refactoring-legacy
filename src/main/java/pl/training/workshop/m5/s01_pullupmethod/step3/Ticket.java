package pl.training.workshop.m5.s01_pullupmethod.step3;

import java.util.Objects;

import pl.training.workshop.shared.Money;

/**
 * Krok 3 sceny s01 (rozwiązanie): Pull Up Method dla {@code label()}.
 *
 * Co się zmieniło: trzy identyczne metody z podklas stały się jedną metodą bazy. Metoda jest
 * {@code final}, bo format etykiety ma być wspólny dla wszystkich biletów, a wariantem jest tylko cena.
 *
 * Zachowanie bez zmian. Koszt: bilet z innym formatem etykiety wymaga świadomej zmiany kontraktu bazy,
 * a podklasa spoza repozytorium, która miała własne {@code label()}, przestanie się kompilować
 * (to zamierzone: lepszy błąd kompilacji niż ciche nadpisanie).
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

    public abstract Money price();

    // przeniesione w kroku 3 z trzech podklas; final zamyka format etykiety
    public final String label() {
        return title() + ": " + price();
    }
}
