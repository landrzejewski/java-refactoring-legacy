package pl.training.workshop.m4.s06_inlinemethod.start;

import java.math.BigDecimal;
import java.time.LocalTime;

import pl.training.workshop.m4.s06_inlinemethod.Ticket;

/**
 * Start: cennik kasy. total składa cenę biletu i opłatę rezerwacyjną.
 *
 * <p>Co boli: w klasie jest kilka bardzo krótkich metod, przez które trzeba "przeskakiwać", żeby
 * zobaczyć, co naprawdę liczy total. Część z nich tylko przekazuje wywołanie dalej i nie dodaje
 * żadnego znaczenia.
 *
 * <p>Na co patrzeć, zanim cokolwiek wkleisz (Inline Method): czy metoda jest prywatna, ile ma wywołań
 * i czy ktoś ją nadpisuje. Klasa nie jest final, a w pakiecie jest podklasa OnlineTicketPricing.
 */
public class TicketPricing {
    private static final BigDecimal MORNING_REDUCTION = new BigDecimal("5.00");

    public BigDecimal total(Ticket ticket) {
        return addFee(price(ticket));
    }

    public BigDecimal price(Ticket ticket) {
        BigDecimal price = base(ticket);
        return ticket.start().isBefore(LocalTime.NOON) ? price.subtract(MORNING_REDUCTION) : price;
    }

    /** Kasa nie pobiera opłaty rezerwacyjnej. Nadpisywane w OnlineTicketPricing. */
    protected BigDecimal bookingFee() {
        return new BigDecimal("0.00");
    }

    private BigDecimal base(Ticket ticket) {
        return basePrice(ticket.format());
    }

    private BigDecimal addFee(BigDecimal price) {
        return price.add(bookingFee());
    }

    private static BigDecimal basePrice(int format) {
        return switch (format) {
            case 3 -> new BigDecimal("40.00");
            case 2 -> new BigDecimal("32.00");
            default -> new BigDecimal("25.00");
        };
    }
}
