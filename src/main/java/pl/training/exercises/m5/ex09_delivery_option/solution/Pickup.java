package pl.training.exercises.m5.ex09_delivery_option.solution;

/** Odbiór osobisty w sklepie (rekord, konstruktor bez zmian). */
public record Pickup(String storeId) implements DeliveryOption {
}
