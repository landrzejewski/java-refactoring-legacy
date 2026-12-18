package pl.training.exercises.m9.ex01_free_shipping_boundary.solution;

import java.math.BigDecimal;

import pl.training.exercises.m9.ex01_free_shipping_boundary.Checkout;
import pl.training.exercises.m9.ex01_free_shipping_boundary.Delivery;
import pl.training.exercises.m9.ex01_free_shipping_boundary.OrderSummary;
import pl.training.exercises.m9.ex01_free_shipping_boundary.solution.orders.OrderService;
import pl.training.exercises.m9.ex01_free_shipping_boundary.solution.shipping.Shipping;

/** Składa sklep z modułów. Punkt wejścia używany przez testy - nie zmieniaj sygnatury konstruktora. */
public class ShopApp implements Checkout {
    private final OrderService orders = new OrderService(new Shipping());

    @Override
    public OrderSummary summarize(BigDecimal goodsValue, Delivery delivery) {
        return orders.summarize(goodsValue, delivery);
    }

    @Override
    public BigDecimal missingForFreeShipping(BigDecimal goodsValue) {
        return orders.missingForFreeShipping(goodsValue);
    }
}
