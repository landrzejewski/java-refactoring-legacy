package pl.training.workshop.m3.s03_falseabstraction.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Krok 1: Inline Method (wszystkie wywołania, potem usunięcie {@code Pricing}). Kod wspólnej metody
 * wrócił do kasy biletowej razem z flagami. Argument, który był stałą ({@code pass = false}), stał
 * się zmienną lokalną, a {@code quantity} zastąpiła liczba 1.
 * <p>Po co: widać, które części nigdy nie dotyczyły biletu (gałąź karnetu, warunek {@code !pass},
 * mnożenie przez 1). Kod jest chwilowo nieładny, ale zachowanie się nie zmieniło. Sprzątanie w
 * kroku 2.
 */
public final class TicketCounter {
    public BigDecimal ticket(String format, boolean morning, boolean ownGlasses) {
        boolean pass = false;
        BigDecimal unit;
        if (pass) {
            unit = new BigDecimal("20.00");
        } else {
            unit = switch (format) {
                case "IMAX" -> new BigDecimal("40.00");
                case "3D" -> new BigDecimal("32.00");
                default -> new BigDecimal("25.00");
            };
            if (morning) {
                unit = unit.subtract(new BigDecimal("5.00"));
            }
        }
        if (format.equals("3D") && !ownGlasses && !pass) {
            unit = unit.add(new BigDecimal("3.00"));
        }
        return unit.multiply(BigDecimal.valueOf(1)).setScale(2, RoundingMode.HALF_UP);
    }
}
