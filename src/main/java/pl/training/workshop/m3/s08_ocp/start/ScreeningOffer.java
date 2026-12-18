package pl.training.workshop.m3.s08_ocp.start;

import java.math.BigDecimal;

/**
 * Start: oferta seansu, czyli cena ({@link #price}) i etykieta ({@link #label}) dla formatu
 * podanego napisem. Wiedza o formatach (2D, 3D, IMAX) jest rozsiana po trzech {@code switch}: cena
 * bazowa, dopłata za okulary, etykieta.
 * <p>Dlaczego to boli: kino kupuje salę 4DX, która też wymaga okularów. Trzeba znaleźć i poprawić
 * każdy {@code switch}. Kompilator nie pomoże, bo napis to napis. Zapomniany {@code switch} z
 * gałęzią {@code default} po cichu da złą wartość (4DX bez dopłaty za okulary), a ten bez niej
 * rzuci wyjątek dopiero w czasie działania programu.
 * <p>Gdzie patrzeć: policz, ile miejsc trzeba zmienić, żeby dodać format. Zastanów się, która oś zmian
 * w tej klasie naprawdę rośnie: formaty, a może coś innego?
 */
public final class ScreeningOffer {
    public BigDecimal price(String format, boolean ownGlasses) {
        BigDecimal base = switch (format) {
            case "2D" -> new BigDecimal("25.00");
            case "3D" -> new BigDecimal("32.00");
            case "IMAX" -> new BigDecimal("40.00");
            default -> throw new IllegalArgumentException("nieznany format: " + format);
        };
        BigDecimal glasses = switch (format) {
            case "3D" -> ownGlasses ? BigDecimal.ZERO : new BigDecimal("3.00");
            default -> BigDecimal.ZERO; // nowy format z okularami trafi tu po cichu
        };
        return base.add(glasses);
    }

    public String label(String format) {
        return switch (format) {
            case "2D" -> "2D";
            case "3D" -> "3D - okulary";
            case "IMAX" -> "IMAX - ekran laserowy";
            default -> throw new IllegalArgumentException("nieznany format: " + format);
        };
    }
}
