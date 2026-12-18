package pl.training.workshop.m5.s13_sealed.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s13: otwarta hierarchia biletów.
 *
 * Co jest nie tak: każdy, także kod spoza repozytorium, może dopisać implementację {@code Ticket}.
 * Kompilator nie zna pełnej listy wariantów, więc nie może sprawdzić, czy kod je wszystkie obsłużył.
 *
 * Gdzie patrzeć: {@link PriceCalculator} i jego ostatnie {@code return}.
 */
public interface Ticket {
    Money basePrice();
}
