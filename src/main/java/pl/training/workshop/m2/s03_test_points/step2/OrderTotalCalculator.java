package pl.training.workshop.m2.s03_test_points.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m2.s03_test_points.CustomerOrder;
import pl.training.workshop.m2.s03_test_points.OrderItem;
import pl.training.workshop.m2.s03_test_points.VatRates;

/**
 * Reguła ceny wyodrębniona z {@code OrderConfirmationService}.
 *
 * <p>Krok 2: Extract Variable - stawka odczytana raz na pozycję zamiast dwóch. {@link VatRates} to
 * zależność wewnętrzna bez skutków ubocznych, więc liczba jej wywołań nie należy do zachowania
 * obserwowalnego. Zmienia się tylko test, który ją liczył - to fałszywy alarm.
 */
class OrderTotalCalculator {
    private static final BigDecimal FREE_SHIPPING_ABOVE = new BigDecimal("200.00");
    private static final BigDecimal SHIPPING = new BigDecimal("14.99");

    private final VatRates rates;

    OrderTotalCalculator(VatRates rates) {
        this.rates = rates;
    }

    BigDecimal total(CustomerOrder order) {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : order.items()) {
            BigDecimal net = item.unitNet().multiply(BigDecimal.valueOf(item.quantity()));
            BigDecimal rate = rates.rateFor(item.category());
            if (rate.signum() == 0) {
                total = total.add(net);
            } else {
                BigDecimal gross = net.multiply(BigDecimal.ONE.add(rate));
                total = total.add(gross.setScale(2, RoundingMode.HALF_UP));
            }
        }
        // darmowa dostawa POWYŻEJ 200 zł
        if (total.compareTo(FREE_SHIPPING_ABOVE) > 0) {
            return total;
        }
        return total.add(SHIPPING);
    }
}
