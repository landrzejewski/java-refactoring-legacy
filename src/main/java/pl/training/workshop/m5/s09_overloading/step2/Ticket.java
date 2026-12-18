package pl.training.workshop.m5.s09_overloading.step2;

import java.util.Objects;

import pl.training.workshop.shared.Money;

/**
 * Krok 2 sceny s09 (rozwiązanie): {@code equals(Object)} z {@code @Override} i {@code hashCode()}.
 *
 * Co się zmieniło: przeciążenie {@code equals(Ticket)} zastąpione prawdziwym nadpisaniem (Generate
 * equals() and hashCode(), szablon z {@code getClass()}). Adnotacja {@code @Override} zamienia cichy błąd
 * przeciążenia w błąd kompilacji. {@code hashCode()} liczony z tych samych pól, żeby równe bilety
 * działały w {@code HashSet} i {@code HashMap}.
 *
 * Dlaczego {@code getClass()}, a nie {@code instanceof}: bilet studencki i normalny na ten sam film za
 * tę samą cenę bazową to różne pozycje, a porównanie przez {@code instanceof} łamałoby symetrię
 * {@code equals} między bazą a podklasą.
 */
public class Ticket {
    private final String title;
    private final Money basePrice;

    public Ticket(String title, Money basePrice) {
        this.title = title;
        this.basePrice = basePrice;
    }

    public String title() {
        return title;
    }

    public Money basePrice() {
        return basePrice;
    }

    public int discountPercent() {
        return 0;
    }

    @Override
    // zmienione w kroku 2: nadpisanie Object.equals, kompilator to sprawdza
    public boolean equals(Object other) {
        return other != null && getClass() == other.getClass()
                && title.equals(((Ticket) other).title) && basePrice.equals(((Ticket) other).basePrice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, basePrice);
    }
}
