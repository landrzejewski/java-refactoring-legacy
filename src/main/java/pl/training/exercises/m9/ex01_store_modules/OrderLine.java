package pl.training.exercises.m9.ex01_store_modules;

/** Pozycja zamówienia składanego przez klienta - część kontraktu. */
public record OrderLine(String sku, int quantity) {
}
