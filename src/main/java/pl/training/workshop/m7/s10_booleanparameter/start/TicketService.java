package pl.training.workshop.m7.s10_booleanparameter.start;

import java.math.BigDecimal;

/**
 * Start: sprzedaż biletów z dwiema flagami w publicznym API.
 *
 * Co jest nie tak: wywołanie book("Diuna", "IMAX", 2, true, false) nie mówi, co znaczy
 * true, a co false. Trzeba otworzyć sygnaturę. Dwa argumenty tego samego typu można
 * zamienić miejscami bez błędu kompilacji, a każda flaga podwaja liczbę ścieżek do przetestowania.
 *
 * Gdzie patrzeć: dwie flagi grają różne role. online wybiera wariant działania (kanał
 * sprzedaży: opłata i napis "online" albo "kasa"). ownGlasses opisuje stan rzeczy
 * (klient ma własne okulary 3D). Nie każdy boolean jest zapachem i nie każdy usuwa się tak samo.
 */
public final class TicketService {
    private static final BigDecimal GLASSES = new BigDecimal("3.00");
    private static final BigDecimal FEE = new BigDecimal("2.00");

    public String book(String title, String format, int seats, boolean online, boolean ownGlasses) {
        BigDecimal base = switch (format) {
            case "IMAX" -> new BigDecimal("40.00");
            case "3D" -> new BigDecimal("32.00");
            default -> new BigDecimal("25.00");
        };
        BigDecimal count = BigDecimal.valueOf(seats);
        BigDecimal total = base.multiply(count);
        if (format.equals("3D") && !ownGlasses) {
            total = total.add(GLASSES.multiply(count));
        }
        if (online) {
            total = total.add(FEE.multiply(count));
        }
        return title + " " + format + " x" + seats + (online ? " online" : " kasa") + ": " + total;
    }
}
