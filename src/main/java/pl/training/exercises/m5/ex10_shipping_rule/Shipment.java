package pl.training.exercises.m5.ex10_shipping_rule;

/** Przesyłka - typ bazowy hierarchii przesyłek. Wspólny dla start i solution; nie zmieniaj go. */
public abstract class Shipment {
    private final String number;

    protected Shipment(String number) {
        this.number = number;
    }

    public String number() {
        return number;
    }
}
