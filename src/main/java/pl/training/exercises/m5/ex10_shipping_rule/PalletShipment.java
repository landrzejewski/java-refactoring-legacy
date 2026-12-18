package pl.training.exercises.m5.ex10_shipping_rule;

/** Paleta, opcjonalnie z rozładunkiem windą. Nie zmieniaj jej. */
public final class PalletShipment extends Shipment {
    private final boolean needsLift;

    public PalletShipment(String number, boolean needsLift) {
        super(number);
        this.needsLift = needsLift;
    }

    public boolean needsLift() {
        return needsLift;
    }
}
