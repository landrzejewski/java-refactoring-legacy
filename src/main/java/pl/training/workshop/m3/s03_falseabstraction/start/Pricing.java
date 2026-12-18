package pl.training.workshop.m3.s03_falseabstraction.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Start: "uniwersalna" wycena biletów i karnetów (karnet: 20.00 za każde wejście na seans 2D).
 * Jedna metoda {@link #price} z pięcioma parametrami, w tym trzema flagami {@code boolean}.
 * <p>Problem: bilet i karnet to dwie różne reguły z różnymi właścicielami. Wspólna metoda trzyma je
 * razem tylko dlatego, że obie kończą się mnożeniem ceny przez liczbę sztuk. Każdy wywołujący
 * podaje argumenty, które go nie dotyczą, a każda nowa reguła dokłada kolejną flagę.
 * <p>Dlaczego to boli: zmiana reguły biletów (np. nowa dopłata) wymaga edycji kodu, przez który
 * przechodzi też karnet, i zgadywania, jak zachowa się każda kombinacja flag. Przy pięciu
 * argumentach, w tym trzech {@code boolean}, łatwo też pomylić ich kolejność w wywołaniu.
 * <p>Gdzie patrzeć: warunek {@code !pass} przy okularach i argumenty "na wszelki wypadek" w
 * {@code PassCounter}.
 */
public final class Pricing {
    public BigDecimal price(String format, int quantity, boolean pass,
                            boolean morning, boolean ownGlasses) {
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
        if (format.equals("3D") && !ownGlasses && !pass) { // "!pass" istnieje tylko dla karnetu
            unit = unit.add(new BigDecimal("3.00"));
        }
        return unit.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }
}
