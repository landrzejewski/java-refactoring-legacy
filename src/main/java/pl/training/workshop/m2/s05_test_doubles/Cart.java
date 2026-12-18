package pl.training.workshop.m2.s05_test_doubles;

import java.util.List;

/** Koszyk: kraj dostawy (decyduje o stawce podatku) i pozycje. Nie zmieniaj. */
public record Cart(String country, List<CartLine> lines) {
}
