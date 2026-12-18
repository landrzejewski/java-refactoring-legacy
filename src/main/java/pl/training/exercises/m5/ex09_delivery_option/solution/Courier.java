package pl.training.exercises.m5.ex09_delivery_option.solution;

/** Kurier pod wskazany adres (rekord, konstruktor bez zmian). */
public record Courier(String address) implements DeliveryOption {
}
