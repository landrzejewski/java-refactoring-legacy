package pl.training.workshop.m5.s09_sealed.step2;

/** Płatność BLIK jako rekord. Konstruktor {@code Blik(String)} bez zmian. */
public record Blik(String phone) implements PaymentMethod {
}
