package pl.training.workshop.m3.s00_design_cost.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m3.s00_design_cost.Category;
import pl.training.workshop.m3.s00_design_cost.Line;

/**
 * Jedyny właściciel reguły VAT (slajd 3.1, DRY). Koszyk, faktura i paragon pytają o stawkę tutaj.
 * Zmiana stawki dla książek to jedna linia; litera PTU wynika ze stawki, więc zmienia się razem z nią.
 */
final class TaxPolicy {
    private static final BigDecimal FIVE = new BigDecimal("0.05");
    private static final BigDecimal EIGHT = new BigDecimal("0.08");
    private static final BigDecimal TWENTY_THREE = new BigDecimal("0.23");

    BigDecimal rate(Category category) {
        return switch (category) {
            case BOOK -> FIVE;
            case FOOD -> EIGHT;
            case ELECTRONICS -> TWENTY_THREE;
        };
    }

    /** VAT pozycji zaokrąglony do grosza - od każdej pozycji osobno. */
    BigDecimal vat(Line line) {
        return line.net().multiply(rate(line.category())).setScale(2, RoundingMode.HALF_UP);
    }

    BigDecimal gross(Line line) {
        return line.net().add(vat(line)).setScale(2, RoundingMode.HALF_UP);
    }

    /** Litera PTU wynika ze stawki (tabela z ustawy), a nie z kategorii. */
    String ptuLetter(Category category) {
        BigDecimal rate = rate(category);
        if (rate.equals(TWENTY_THREE)) {
            return "A";
        }
        if (rate.equals(EIGHT)) {
            return "B";
        }
        return "C";
    }
}
