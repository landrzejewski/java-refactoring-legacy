package pl.training.workshop.m4.s06_inlinemethod.step1;

import java.math.BigDecimal;
import java.time.LocalTime;

import pl.training.workshop.m4.s06_inlinemethod.Ticket;

/**
 * Krok 1: Inline Method (⌥⌘N) dla prywatnego delegata base(Ticket).
 *
 * <p>Co się zmieniło: price woła od razu {@code basePrice(ticket.format())}, a base zniknęło.
 * To najbezpieczniejszy możliwy przypadek: metoda prywatna (nikt jej nie nadpisze), jedno wywołanie,
 * a nazwa base nie mówiła nic ponad basePrice.
 * Bez zmian: kwoty w kasie i w internecie. Co zostaje: addFee (krok 2) i hak bookingFee.
 */
public class TicketPricing {
    private static final BigDecimal MORNING_REDUCTION = new BigDecimal("5.00");

    public BigDecimal total(Ticket ticket) {
        return addFee(price(ticket));
    }

    public BigDecimal price(Ticket ticket) {
        BigDecimal price = basePrice(ticket.format());
        return ticket.start().isBefore(LocalTime.NOON) ? price.subtract(MORNING_REDUCTION) : price;
    }

    /** Kasa nie pobiera opłaty rezerwacyjnej. Nadpisywane w OnlineTicketPricing. */
    protected BigDecimal bookingFee() {
        return new BigDecimal("0.00");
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
