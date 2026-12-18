package pl.training.workshop.m5.s04_extract_subclass.step4;

import java.math.BigDecimal;

/**
 * Krok 3: wariant „wniesienie” ma własne dane ({@code floor} jako {@code int}, bez {@code null}) i własne
 * zachowanie. Gałęzie {@code if (carryIn)} z klasy bazowej stały się nadpisaniami.
 */
public final class CarryInShipment extends Shipment {
    private final int floor;

    CarryInShipment(String address, BigDecimal weightKg, int floor) {
        super(address, weightKg);
        this.floor = floor;
    }

    @Override
    public boolean needsDeliveryAppointment() {
        return true;
    }

    @Override
    public BigDecimal cost() {
        return super.cost().add(FEE_PER_FLOOR.multiply(BigDecimal.valueOf(floor)));
    }

    @Override
    public String label() {
        return super.label() + " (wniesienie, piętro " + floor + ")";
    }

    @Override
    public boolean requiresTwoCouriers() {
        return floor > 3 && isHeavy();
    }
}
