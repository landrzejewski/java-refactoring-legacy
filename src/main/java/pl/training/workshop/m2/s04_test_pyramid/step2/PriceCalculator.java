package pl.training.workshop.m2.s04_test_pyramid.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m2.s04_test_pyramid.OrderLine;
import pl.training.workshop.m2.s04_test_pyramid.PriceRules;

/**
 * Reguła ceny wyodrębniona z {@code ShopApp} (Extract Class): czyste obliczenie bez plików i poczty.
 * Od tego kroku granice reguły sprawdzają szybkie testy jednostkowe, a nie test przez pliki.
 */
public class PriceCalculator implements PriceRules {
    private static final Map<String, BigDecimal> PRICES = Map.of(
            "A-100", new BigDecimal("45.00"),
            "B-200", new BigDecimal("120.00"),
            "C-300", new BigDecimal("9.99"),
            "D-400", new BigDecimal("5.00"));
    private static final int BULK_FROM_ITEMS = 10;
    private static final BigDecimal BULK_FACTOR = new BigDecimal("0.95");
    private static final BigDecimal FREE_SHIPPING_FROM = new BigDecimal("200.00");
    private static final BigDecimal SHIPPING = new BigDecimal("14.99");

    @Override
    public boolean knows(String sku) {
        return PRICES.containsKey(sku);
    }

    @Override
    public BigDecimal total(List<OrderLine> lines) {
        BigDecimal sum = BigDecimal.ZERO;
        int items = 0;
        for (OrderLine line : lines) {
            BigDecimal price = PRICES.get(line.sku());
            if (price == null) {
                throw new IllegalArgumentException("unknown product " + line.sku());
            }
            sum = sum.add(price.multiply(BigDecimal.valueOf(line.quantity())));
            items += line.quantity();
        }
        if (items >= BULK_FROM_ITEMS) {
            sum = sum.multiply(BULK_FACTOR).setScale(2, RoundingMode.HALF_UP);
        }
        if (sum.compareTo(FREE_SHIPPING_FROM) < 0) {
            sum = sum.add(SHIPPING);
        }
        return sum;
    }
}
