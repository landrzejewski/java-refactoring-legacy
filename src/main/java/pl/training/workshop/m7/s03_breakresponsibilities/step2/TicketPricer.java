package pl.training.workshop.m7.s03_breakresponsibilities.step2;

import java.math.BigDecimal;

import pl.training.workshop.m7.s03_breakresponsibilities.BookingRequest;

/**
 * Cennik rezerwacji - właściciel: dział finansów (krok 2, Extract Class).
 *
 * Kod przeniesiony dosłownie z BookingDesk: cena formatu za miejsce plus 10.00 za miejsce VIP
 * (numer 10 i wyżej). Zmiana cennika dotyka teraz tylko tej klasy.
 */
final class TicketPricer {
    Pricing price(BookingRequest request) {
        BigDecimal base = switch (request.format()) {
            case "IMAX" -> new BigDecimal("40.00");
            case "3D" -> new BigDecimal("32.00");
            default -> new BigDecimal("25.00");
        };
        BigDecimal total = BigDecimal.ZERO;
        int vipSeats = 0;
        for (String seat : request.seats()) {
            total = total.add(base);
            if (Integer.parseInt(seat.substring(1)) >= 10) {
                total = total.add(new BigDecimal("10.00"));
                vipSeats++;
            }
        }
        return new Pricing(total, vipSeats);
    }
}
