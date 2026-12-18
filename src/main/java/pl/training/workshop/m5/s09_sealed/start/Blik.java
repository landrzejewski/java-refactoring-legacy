package pl.training.workshop.m5.s09_sealed.start;

/** Płatność BLIK. Konstruktor {@code Blik(String)} jest punktem wejścia testów - nie zmieniaj sygnatury. */
public class Blik implements PaymentMethod {
    private final String phone;

    public Blik(String phone) {
        this.phone = phone;
    }

    public String getPhone() {
        return phone;
    }
}
