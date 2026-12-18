package pl.training.workshop.m5.s01_pullupmethod.step3;

import pl.training.workshop.shared.Money;

/**
 * Krok 3 sceny s01: klient pracuje na typie bazowym.
 *
 * Co się zmieniło: {@code switch} tylko wybiera i tworzy bilet, a {@code label()} jest wołane raz,
 * na zmiennej typu {@code Ticket} (Extract Variable). Wynik dla każdego rodzaju biletu bez zmian.
 */
public final class BoxOffice {
    public String label(String kind, String title, Money basePrice) {
        Ticket ticket = switch (kind) {
            case "STUDENT" -> new StudentTicket(title, basePrice);
            case "VIP" -> new VipTicket(title, basePrice);
            default -> new StandardTicket(title, basePrice);
        };
        // zmienione w kroku 3: jedno wywołanie przez typ bazowy zamiast trzech w gałęziach
        return ticket.label();
    }
}
