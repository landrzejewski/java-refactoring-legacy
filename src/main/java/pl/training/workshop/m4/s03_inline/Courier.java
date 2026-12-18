package pl.training.workshop.m4.s03_inline;

import java.util.List;

/** Kurier współpracujący ze sklepem i jego doręczenia z ostatniego miesiąca. Kontrakt - nie zmieniaj. */
public record Courier(String name, List<Delivery> deliveries) {
}
