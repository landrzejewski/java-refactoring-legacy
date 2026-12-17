package pl.training.exercises.m6.ex02_orders.solution;

import pl.training.exercises.m6.ex02_orders.OrderData;
import pl.training.exercises.m6.ex02_orders.OrderStatus;

/** Zdarzenie: zamówienie przeszło z jednego statusu w drugi. */
record StatusChange(OrderData order, OrderStatus from, OrderStatus to, String trackingNumber) {
}
