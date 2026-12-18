package pl.training.workshop.m9.s06_modularmonolith.step1.loyalty;

import pl.training.workshop.m9.s06_modularmonolith.step1.LegacyDb;

/**
 * Krok 1: program lojalnościowy jako moduł, na razie tylko odczyt. Punkty nalicza i odbiera sprzedaż, pisząc
 * wprost do mapy LOYALTY w {@code LegacyDb}.
 */
public final class Loyalty {
    public int points(String email) {
        return LegacyDb.LOYALTY.getOrDefault(email, 0);
    }
}
