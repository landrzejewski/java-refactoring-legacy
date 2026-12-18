package pl.training.workshop.m9.s03_packages_to_modules.step3.orders;

import java.math.BigDecimal;

/** Wejście HTTP składania zamówień (tu bez HTTP: tylko przekazanie do usługi). */
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    public String placeOrder(String customerId, String productId, int quantity, BigDecimal unitPrice) {
        return orderService.placeOrder(customerId, productId, quantity, unitPrice);
    }
}
