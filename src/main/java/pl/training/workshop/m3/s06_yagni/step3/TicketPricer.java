package pl.training.workshop.m3.s06_yagni.step3;

import java.math.BigDecimal;

import pl.training.workshop.m3.s06_yagni.TicketQuote;

/**
 * Krok 3 (rozwiązanie): Inline Class dla obu reguł i Safe Delete interfejsu {@code PricingRule}.
 * Dwie aktualne reguły to dwa nazwane warunki, {@link #isMorning} i {@link #isVip}, oraz dwie
 * stałe. Końcowe zaokrąglenie zniknęło, bo wszystkie kwoty mają już dwa miejsca po przecinku.
 * <p>Czego YAGNI nie zabrania i co tu zostaje: testy każdej reguły, nazwane stałe i metody, szew
 * testowy (cena liczona z danych wejściowych, bez zegara i stanu statycznego). To właśnie one
 * sprawiają, że odłożenie abstrakcji jest bezpieczne.
 * <p>Kiedy wrócić do abstrakcji: gdy pojawi się trzecia reguła z innym właścicielem albo biznes zechce
 * sam konfigurować reguły. Wtedy wydzielimy ją w małych krokach, pod testami, w kształcie, który
 * podyktuje prawdziwe wymaganie.
 */
public final class TicketPricer {
    private static final BigDecimal MORNING_DISCOUNT = new BigDecimal("5.00");
    private static final BigDecimal VIP_SURCHARGE = new BigDecimal("10.00");

    public BigDecimal price(TicketQuote quote) {
        BigDecimal price = basePrice(quote.format());
        if (isMorning(quote)) {
            price = price.subtract(MORNING_DISCOUNT);
        }
        if (isVip(quote)) {
            price = price.add(VIP_SURCHARGE);
        }
        return price;
    }

    private boolean isMorning(TicketQuote quote) {
        return quote.start().getHour() < 12;
    }

    private boolean isVip(TicketQuote quote) {
        return quote.row() >= quote.vipFromRow();
    }

    private BigDecimal basePrice(String format) {
        return switch (format) {
            case "IMAX" -> new BigDecimal("40.00");
            case "3D" -> new BigDecimal("32.00");
            default -> new BigDecimal("25.00");
        };
    }
}
