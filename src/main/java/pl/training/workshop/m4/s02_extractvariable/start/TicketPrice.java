package pl.training.workshop.m4.s02_extractvariable.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;

import pl.training.workshop.m4.s02_extractvariable.TicketRequest;

/**
 * Start: cała cena biletu w jednym wyrażeniu (ponad dziesięć linii jednej instrukcji return).
 *
 * <p>Co boli: w środku siedzi osiem operatorów ?:, część zagnieżdżonych, i żaden fragment nie ma
 * nazwy. Żeby odpowiedzieć na pytanie "skąd 32.00?" albo "gdzie jest dopłata VIP?", trzeba
 * policzyć całe wyrażenie w głowie. Debugger też nie pokaże wartości pośrednich.
 *
 * <p>Na co patrzeć: które fragmenty to pojęcia z cennika (cena bazowa, zniżka, dopłaty), a które
 * to warunki. Uważaj na row: to Integer i bywa null (wolna widownia). Wyrażenie jest dziś
 * zapisane tak, że null nigdy nie trafia do porównania z liczbą.
 */
public final class TicketPrice {
    public BigDecimal price(TicketRequest r) {
        return (r.format() == 3 ? new BigDecimal("40.00")
                        : r.format() == 2 ? new BigDecimal("32.00") : new BigDecimal("25.00"))
                .multiply(BigDecimal.valueOf(100 - (r.type().equals("S") ? 25
                        : r.type().equals("E") ? 30 : r.type().equals("C") ? 40 : 0)))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                .subtract(r.start().isBefore(LocalTime.NOON)
                        ? new BigDecimal("5.00") : BigDecimal.ZERO)
                // row to Integer: null oznacza wolną widownię bez numerowanych miejsc
                .add(r.row() != null && r.row() >= 10 ? new BigDecimal("10.00") : BigDecimal.ZERO)
                .add(r.format() == 2 && !r.ownGlasses() ? new BigDecimal("3.00") : BigDecimal.ZERO);
    }
}
