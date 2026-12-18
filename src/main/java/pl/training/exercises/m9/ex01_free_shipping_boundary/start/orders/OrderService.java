package pl.training.exercises.m9.ex01_free_shipping_boundary.start.orders;

import java.math.BigDecimal;

import pl.training.exercises.m9.ex01_free_shipping_boundary.Delivery;
import pl.training.exercises.m9.ex01_free_shipping_boundary.OrderSummary;
import pl.training.exercises.m9.ex01_free_shipping_boundary.start.shipping.ShippingRates;

/**
 * Start: moduł zamówień sam stosuje regułę darmowej dostawy działu wysyłki - w dwóch miejscach
 * (opłata i komunikat „brakuje do darmowej dostawy”). Zmianę progu albo nowy rodzaj dostawy zgłasza wysyłka,
 * a wprowadzać trzeba ją tutaj.
 */
public class OrderService {

    public OrderSummary summarize(BigDecimal goodsValue, Delivery delivery) {
        BigDecimal fee;
        if (delivery == Delivery.EXPRESS) {
            fee = ShippingRates.EXPRESS_FEE;
        } else if (goodsValue.compareTo(ShippingRates.FREE_SHIPPING_THRESHOLD) >= 0) {
            fee = BigDecimal.ZERO;
        } else {
            fee = ShippingRates.STANDARD_FEE;
        }
        return new OrderSummary(goodsValue, fee, goodsValue.add(fee));
    }

    public BigDecimal missingForFreeShipping(BigDecimal goodsValue) {
        BigDecimal missing = ShippingRates.FREE_SHIPPING_THRESHOLD.subtract(goodsValue);
        return missing.signum() > 0 ? missing : BigDecimal.ZERO;
    }
}
