package pl.training.workshop.m5.s13_sealed.step1;

import pl.training.workshop.shared.Money;

/**
 * Krok 1: sealed - zamknięta lista wariantów w jednym miejscu. Rekordy są final, więc spełniają
 * warunek permits bez zmian. Kod spoza listy nie może już implementować Ticket.
 */
// zmienione w kroku 1: zamknięta lista wariantów
/**
 * Krok 1 sceny s13: hierarchia zamknięta przez {@code sealed} (Seal class w IntelliJ).
 *
 * Co się zmieniło: {@code permits} wymienia wszystkie dozwolone implementacje w jednym miejscu.
 * Rekordy są z natury {@code final}, więc spełniają wymaganie {@code sealed} bez zmian. Kod spoza tej
 * listy nie może już implementować {@code Ticket}.
 *
 * Zmiana zachowania (zamierzona): obcy typ biletu nie przejdzie. Samo {@code sealed} nie naprawia
 * jeszcze kalkulatora, bo łańcuch {@code if} nie jest sprawdzany pod kątem kompletności.
 */
public sealed interface Ticket permits StandardTicket, StudentTicket, SeniorTicket {
    Money basePrice();
}
