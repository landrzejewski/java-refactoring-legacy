package pl.training.workshop.m9.s06_modularmonolith.step1.loyalty;

import pl.training.workshop.m9.s06_modularmonolith.step1.LegacyDb;

/** Program lojalnościowy. Na razie tylko odczyt: punkty nalicza i odbiera sprzedaż. */
public final class Loyalty {
    public int points(String email) {
        return LegacyDb.LOYALTY.getOrDefault(email, 0);
    }
}
