package pl.training.exercises.m5.ex09_delivery_option.start;

/** Odbiór osobisty w sklepie. Konstruktor {@code Pickup(String)} jest punktem wejścia testów - nie zmieniaj go. */
public class Pickup implements DeliveryOption {
    private final String storeId;

    public Pickup(String storeId) {
        this.storeId = storeId;
    }

    public String getStoreId() {
        return storeId;
    }
}
