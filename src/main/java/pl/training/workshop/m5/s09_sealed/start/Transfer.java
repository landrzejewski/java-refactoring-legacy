package pl.training.workshop.m5.s09_sealed.start;

/** Przelew tradycyjny. Konstruktor {@code Transfer(String)} jest punktem wejścia testów - nie zmieniaj sygnatury. */
public class Transfer implements PaymentMethod {
    private final String iban;

    public Transfer(String iban) {
        this.iban = iban;
    }

    public String getIban() {
        return iban;
    }
}
