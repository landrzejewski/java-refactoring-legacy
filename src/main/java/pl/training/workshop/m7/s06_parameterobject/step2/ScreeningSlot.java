package pl.training.workshop.m7.s06_parameterobject.step2;

import java.time.LocalDate;

/**
 * Krok 2: typ przyciąga zachowanie - label() opisuje termin (Move Method z planera).
 *
 * Rekord nadal niczego nie sprawdza: przeniesienie walidacji zmieniłoby moment błędu,
 * więc robimy je osobno w kroku 3.
 */
public record ScreeningSlot(String screeningId, LocalDate date, int hall, String format) {
    public String label() {
        return screeningId + " " + date + " sala " + hall + " (" + format + ")";
    }
}
