package pl.training.workshop.m5.s09_sealed.step3;

/** Przelew tradycyjny jako rekord. Konstruktor {@code Transfer(String)} bez zmian. */
public record Transfer(String iban) implements PaymentMethod {
}
