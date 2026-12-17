package pl.training.exercises.m3.ex03_shop_checkout.solution.app;

import pl.training.exercises.m3.ex03_shop_checkout.solution.domain.Order;

public record PlacedOrder(String number, String email, Order order) {
}
