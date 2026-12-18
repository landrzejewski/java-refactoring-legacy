package pl.training.workshop.m5.s01_pullupmethod.step1;

import pl.training.workshop.shared.Money;

/**
 * Krok 1 sceny s01: bez zmian. Klient nadal zna konkretne klasy biletów.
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
