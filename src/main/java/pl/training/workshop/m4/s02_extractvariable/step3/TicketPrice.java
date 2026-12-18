package pl.training.workshop.m4.s02_extractvariable.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;

import pl.training.workshop.m4.s02_extractvariable.TicketRequest;

/**
 * Krok 3 (rozwiązanie): Extract Variable dla kwot: morningReduction, vipSurcharge, glassesFee.
 *
 * <p>Co się zmieniło: ostatnia instrukcja czyta się jak paragon: cena po zniżce minus poranek
 * plus VIP plus okulary, w tej samej kolejności co w start. Bez zmian: wynik i miejsce zaokrąglenia.
 *
 * <p>Co zostaje na później: liczby nadal są literałami (scena s03, Replace Magic Literal),
 * a wybór ceny bazowej i zniżki prosi się o własne metody (scena s04, Extract Method).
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
        BigDecimal morningReduction = morning ? new BigDecimal("5.00") : BigDecimal.ZERO;
        BigDecimal vipSurcharge = vipSeat ? new BigDecimal("10.00") : BigDecimal.ZERO;
        BigDecimal glassesFee = needsGlasses ? new BigDecimal("3.00") : BigDecimal.ZERO;
        return discountedPrice.subtract(morningReduction).add(vipSurcharge).add(glassesFee);
    }
}
