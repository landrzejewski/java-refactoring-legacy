package pl.training.exercises.m5.ex09_delivery_option.start;

/** Kurier pod wskazany adres. Konstruktor {@code Courier(String)} jest punktem wejścia testów - nie zmieniaj go. */
public class Courier implements DeliveryOption {
    private final String address;

    public Courier(String address) {
        this.address = address;
    }

    public String getAddress() {
        return address;
    }
}
