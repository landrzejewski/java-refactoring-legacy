package pl.training.workshop.m9.s03_packages_to_modules.start.controller;

import java.math.BigDecimal;

import pl.training.workshop.m9.s03_packages_to_modules.start.service.OrderService;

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
