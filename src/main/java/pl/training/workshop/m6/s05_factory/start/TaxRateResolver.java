package pl.training.workshop.m6.s05_factory.start;

import java.math.BigDecimal;

import pl.training.workshop.m6.s05_factory.Order;

/** Stawka VAT: 5% dla zamówień z samymi książkami, 23% dla pozostałych. */
public class TaxRateResolver {
    public BigDecimal rateFor(Order order) {
        boolean booksOnly = order.lines().stream().allMatch(line -> line.category().equals("BOOK"));
        return booksOnly ? new BigDecimal("0.05") : new BigDecimal("0.23");
    }
}
