package pl.training.workshop.m7.s04_removeduplication.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Kasa po ujednoliceniu zapisu (krok 1; w kroku 2 bez zmian).
 *
 * Co się zmieniło w kroku 1: stałe GROUP_SIZE i GROUP_DISCOUNT, warunek ">= GROUP_SIZE"
 * zamiast "> 9", zmienna tickets zamiast sum. To ten sam kształt kodu co w WebShop.
 *
 * Bez zmian: wyniki dla każdego koszyka (">= 10" i "> 9" są równoważne dla liczb całkowitych).
 */
public final class BoxOffice {
    private static final int GROUP_SIZE = 10;
    private static final BigDecimal GROUP_DISCOUNT = new BigDecimal("0.10");

    public BigDecimal total(List<BigDecimal> ticketPrices) {
        BigDecimal tickets = BigDecimal.ZERO;
        for (BigDecimal price : ticketPrices) {
            tickets = tickets.add(price);
        }
        if (ticketPrices.size() >= GROUP_SIZE) {
            BigDecimal discount = tickets.multiply(GROUP_DISCOUNT).setScale(2, RoundingMode.HALF_UP);
            tickets = tickets.subtract(discount);
        }
        return tickets.setScale(2, RoundingMode.HALF_UP);
    }
}
