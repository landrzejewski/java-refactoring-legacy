package pl.training.exercises.m5.ex03_warehouse;

/** Pozycja dostawy - część kontraktu. Nie zmieniaj tego typu: korzystają z niego testy. */
public record DeliveryLine(String sku, int quantity) {
}
