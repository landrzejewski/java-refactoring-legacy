package pl.training.workshop.m8.s01_branchbyabstraction.step2;

import pl.training.workshop.m8.s01_branchbyabstraction.BookingRequest;
import pl.training.workshop.shared.Money;

/**
 * Krok 2: abstrakcja - kontrakt projektowany pod przyszłą implementację (Money, nie double).
 * <p>
 * To jest "gałąź" w Branch by Abstraction: rozgałęzienie powstaje w kodzie, a nie w systemie
 * kontroli wersji. Gdyby kontrakt przepisać 1:1 ze starej metody ({@code double total(...)}),
 * nowa implementacja odziedziczyłaby problem, który ma usunąć.
 */
public interface TicketPricing {
    Money total(BookingRequest request);
}
