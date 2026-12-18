package pl.training.exercises.m9.ex01_free_shipping_boundary.solution.orders;

import java.math.BigDecimal;

import pl.training.exercises.m9.ex01_free_shipping_boundary.Delivery;
import pl.training.exercises.m9.ex01_free_shipping_boundary.OrderSummary;
import pl.training.exercises.m9.ex01_free_shipping_boundary.solution.shipping.Shipping;

/** Rozwiązanie: zamówienia pytają moduł wysyłki o opłatę. Nie znają progu ani cennika. */
public class OrderService {
    private final Shipping shipping;

    public OrderService(Shipping shipping) {
        this.shipping = shipping;
    }

    public OrderSummary summarize(BigDecimal goodsValue, Delivery delivery) {
        BigDecimal fee = shipping.feeFor(goodsValue, delivery);
        return new OrderSummary(goodsValue, fee, goodsValue.add(fee));
    }

    public BigDecimal missingForFreeShipping(BigDecimal goodsValue) {
        return shipping.missingForFreeShipping(goodsValue);
    }
}
