package pl.training.workshop.m2.s01_observable_behavior;

import java.util.List;

/** Zamówienie odczytane z bazy sklepu. Część kontraktu sceny - nie zmieniaj. */
public record OrderData(String id, String customerId, List<OrderLine> lines) {
}
