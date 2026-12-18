package pl.training.workshop.m5.s09_sealed.start;

/** Płatność kartą. Konstruktor {@code Card(String)} jest punktem wejścia testów - nie zmieniaj sygnatury. */
public class Card implements PaymentMethod {
    private final String number;

    public Card(String number) {
        this.number = number;
    }

    public String getNumber() {
        return number;
    }
}
