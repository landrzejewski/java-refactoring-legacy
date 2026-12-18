package pl.training.exercises.m5.ex09_delivery_option.start;

/** Paczkomat. Konstruktor {@code Locker(String)} jest punktem wejścia testów - nie zmieniaj go. */
public class Locker implements DeliveryOption {
    private final String lockerId;

    public Locker(String lockerId) {
        this.lockerId = lockerId;
    }

    public String getLockerId() {
        return lockerId;
    }
}
