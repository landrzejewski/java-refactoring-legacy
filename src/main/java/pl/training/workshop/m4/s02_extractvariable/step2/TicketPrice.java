package pl.training.workshop.m4.s02_extractvariable.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;

import pl.training.workshop.m4.s02_extractvariable.TicketRequest;

/**
 * Krok 2: Extract Variable dla warunków: morning, vipSeat, needsGlasses.
 *
 * <p>Co się zmieniło: return nie zawiera już porównań, tylko nazwy warunków. Kluczowa linia to vipSeat:
 * wydzielamy CAŁE wyrażenie razem z osłoną {@code r.row() != null &&}. Gdyby wydzielić samo
 * {@code r.row() >= 10}, porównanie wykonałoby się przed sprawdzeniem null i przy wolnej
 * widowni poleciałby NullPointerException z rozpakowania Integer.
 *
 * <p>Bez zmian: wynik dla każdego biletu. Co zostaje: kwoty "warunek ? kwota : zero" w return (krok 3).
 */
public final class TicketPrice {
    public BigDecimal price(TicketRequest r) {
        BigDecimal basePrice = r.format() == 3 ? new BigDecimal("40.00")
                : r.format() == 2 ? new BigDecimal("32.00") : new BigDecimal("25.00");
        int discountPercent = r.type().equals("S") ? 25
                : r.type().equals("E") ? 30 : r.type().equals("C") ? 40 : 0;
        BigDecimal discountedPrice = basePrice
                .multiply(BigDecimal.valueOf(100 - discountPercent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        boolean morning = r.start().isBefore(LocalTime.NOON);
        boolean vipSeat = r.row() != null && r.row() >= 10; // osłona null razem z porównaniem
        boolean needsGlasses = r.format() == 2 && !r.ownGlasses();
        return discountedPrice
                .subtract(morning ? new BigDecimal("5.00") : BigDecimal.ZERO)
                .add(vipSeat ? new BigDecimal("10.00") : BigDecimal.ZERO)
                .add(needsGlasses ? new BigDecimal("3.00") : BigDecimal.ZERO);
    }
}
