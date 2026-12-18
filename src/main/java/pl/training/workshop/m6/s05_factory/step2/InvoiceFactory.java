package pl.training.workshop.m6.s05_factory.step2;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

import pl.training.workshop.m6.s05_factory.InvoiceNumbers;
import pl.training.workshop.m6.s05_factory.Order;

/**
 * Fabryka faktur (slajd 6.5, „Przeniesienie wiedzy o tworzeniu do Fabryki”). Cała wiedza o tworzeniu
 * faktury jest w jednym miejscu: numeracja, data wystawienia, termin płatności i stawka VAT.
 *
 * <p>Kolejność skutków jest taka jak w starym kodzie: numer pobieramy, zanim faktura sprawdzi pozycje.
 * Dla zamówienia bez pozycji numer przepada. Zmiana tej kolejności to osobna decyzja (slajd „Granice
 * stosowania Fabryki”).
 */
public class InvoiceFactory {
    private static final BigDecimal BOOKS_RATE = new BigDecimal("0.05");
    private static final BigDecimal STANDARD_RATE = new BigDecimal("0.23");

    private final InvoiceNumbers numbers;
    private final Clock clock;

    public InvoiceFactory(InvoiceNumbers numbers, Clock clock) {
        this.numbers = numbers;
        this.clock = clock;
    }

    public Invoice create(Order order) {
        String number = numbers.next();
        LocalDate issued = LocalDate.now(clock);
        return new Invoice(number, issued, issued.plusDays(14), taxFor(order), order.lines(), false, order.prepaid());
    }

    public Invoice createProforma(Order order) {
        LocalDate issued = LocalDate.now(clock);
        return new Invoice("PRO/" + order.id(), issued, issued.plusDays(7), taxFor(order), order.lines(), true, false);
    }

    private BigDecimal taxFor(Order order) {
        boolean booksOnly = order.lines().stream().allMatch(line -> line.category().equals("BOOK"));
        return booksOnly ? BOOKS_RATE : STANDARD_RATE;
    }
}
