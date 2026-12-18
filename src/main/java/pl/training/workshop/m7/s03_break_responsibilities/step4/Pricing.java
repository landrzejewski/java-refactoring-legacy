package pl.training.workshop.m7.s03_break_responsibilities.step4;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m7.s03_break_responsibilities.OrderRequest;
import pl.training.workshop.m7.s03_break_responsibilities.PriceList;
import pl.training.workshop.m7.s03_break_responsibilities.RequestLine;

/** Cennik zamówienia. Aktor: dział finansów. Wydzielony z {@code OrderPlacement} bez zmian w regułach. */
class Pricing {
    private final PriceList prices;

    Pricing(PriceList prices) {
        this.prices = prices;
    }

    Price priceOf(OrderRequest request) {
        BigDecimal net = BigDecimal.ZERO;
        for (RequestLine line : request.lines()) {
            net = net.add(prices.priceOf(line.sku()).multiply(BigDecimal.valueOf(line.quantity())));
        }
        BigDecimal discount = BigDecimal.ZERO;
        if ("WIOSNA10".equals(request.couponCode())) {
            discount = net.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal total = net.subtract(discount);
        return new Price(net, discount, total);
    }
}
