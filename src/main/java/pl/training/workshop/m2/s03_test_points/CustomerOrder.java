package pl.training.workshop.m2.s03_test_points;

import java.util.List;

/** Zamówienie do potwierdzenia. Nie zmieniaj. */
public record CustomerOrder(String id, String email, List<OrderItem> items) {
}
