package pl.training.workshop.m6.s15a_collecting_parameter;

import java.util.List;

/** Zamówienie do walidacji przed przyjęciem. Pola {@code customer} i {@code shippingAddress} mogą być {@code null}. */
public record Order(Customer customer, List<OrderLine> lines, Address shippingAddress) {
}
