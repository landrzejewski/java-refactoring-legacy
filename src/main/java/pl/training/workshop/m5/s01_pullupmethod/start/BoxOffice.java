package pl.training.workshop.m5.s01_pullupmethod.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s01: klient sprzedający bilety.
 *
 * Każda gałąź {@code switch} sama woła {@code label()}, bo metoda istnieje tylko w konkretnych klasach.
 * Klient nie może zapisać biletu w zmiennej typu {@code Ticket} i dopiero potem poprosić o etykietę.
 */
public final class BoxOffice {
    public String label(String kind, String title, Money basePrice) {
        return switch (kind) {
            case "STUDENT" -> new StudentTicket(title, basePrice).label();
            case "VIP" -> new VipTicket(title, basePrice).label();
            default -> new StandardTicket(title, basePrice).label();
        };
    }
}
