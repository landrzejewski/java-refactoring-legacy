package pl.training.workshop.m7.s06_parameterobject.step3;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Krok 3 (rozwiązanie): planer nie waliduje, bo poprawność gwarantuje ScreeningSlot.
 *
 * Co się zmieniło: z ticketPrice() zniknęły kontrola sali i gałąź default z wyjątkiem.
 * Stare sygnatury nadal delegują, ale teraz błąd leci już przy budowie ScreeningSlot,
 * także w describe(), które wcześniej przyjmowało wszystko. To zmiana kontraktu, opisana
 * w ScreeningSlot i udokumentowana w S06ValidationMomentTest.
 *
 * Na później: gdy ostatni klient przejdzie na nowe API, stare sygnatury usuwamy (Safe Delete).
 */
public final class ScreeningPlanner {
    /** @deprecated użyj {@link #describe(ScreeningSlot)} */
    @Deprecated
    public String describe(String screeningId, LocalDate date, int hall, String format) {
        return describe(new ScreeningSlot(screeningId, date, hall, format));
    }

    /** @deprecated użyj {@link #ticketPrice(ScreeningSlot)} */
    @Deprecated
    public BigDecimal ticketPrice(String screeningId, LocalDate date, int hall, String format) {
        return ticketPrice(new ScreeningSlot(screeningId, date, hall, format));
    }

    public String describe(ScreeningSlot slot) {
        return slot.label();
    }

    public BigDecimal ticketPrice(ScreeningSlot slot) {
        return switch (slot.format()) {
            case "2D" -> new BigDecimal("25.00");
            case "3D" -> new BigDecimal("32.00");
            default -> new BigDecimal("40.00"); // IMAX: inny format nie przejdzie przez konstruktor ScreeningSlot
        };
    }
}
