package pl.training.workshop.m5.s13_sealed.step3;

import pl.training.workshop.shared.Money;

/** Krok 3: nowy wariant ChildTicket dopisany do permits - kompilacja PriceCalculator od razu się wywraca. */
// zmienione w kroku 3: nowy wariant na liście
/**
 * Krok 3 sceny s13: nowy wariant {@code ChildTicket} dopisany do {@code permits}.
 *
 * W tej chwili {@code PriceCalculator} przestaje się kompilować, dopóki nie obsłuży nowego biletu.
 */
public sealed interface Ticket permits StandardTicket, StudentTicket, SeniorTicket, ChildTicket {
    Money basePrice();
}
