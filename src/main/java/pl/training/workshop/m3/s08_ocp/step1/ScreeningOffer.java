package pl.training.workshop.m3.s08_ocp.step1;

import java.math.BigDecimal;

/**
 * Krok 1: {@code switch} na enumie {@link Format} bez gałęzi {@code default}. Metody najpierw
 * zamieniają kod na {@code Format}, potem rozgałęziają się po stałych.
 * <p>To jeszcze nie OCP, ale już bezpieczniejszy zamknięty zbiór: nowa stała enuma to błąd kompilacji
 * w każdym {@code switch}, który jej nie obsłuży (wyrażenie {@code switch} musi być wyczerpujące).
 * Dla małego, stabilnego zbioru, do którego przybywa operacji, to bywa wystarczający model.
 * <p>Co zostaje: dodanie formatu wciąż wymaga edycji tej klasy w trzech miejscach. Krok 2 przenosi
 * wiedzę o formacie do samego formatu.
 */
public final class ScreeningOffer {
    public BigDecimal price(String code, boolean ownGlasses) {
        Format format = Format.parse(code);
        BigDecimal base = switch (format) {
            case TWO_D -> new BigDecimal("25.00");
            case THREE_D -> new BigDecimal("32.00");
            case IMAX -> new BigDecimal("40.00");
        };
        BigDecimal glasses = switch (format) {
            case THREE_D -> ownGlasses ? BigDecimal.ZERO : new BigDecimal("3.00");
            case TWO_D, IMAX -> BigDecimal.ZERO;
        };
        return base.add(glasses);
    }

    public String label(String code) {
        return switch (Format.parse(code)) {
            case TWO_D -> "2D";
            case THREE_D -> "3D - okulary";
            case IMAX -> "IMAX - ekran laserowy";
        };
    }
}
