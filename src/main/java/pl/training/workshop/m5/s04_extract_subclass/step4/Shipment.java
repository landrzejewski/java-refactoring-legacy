package pl.training.workshop.m5.s04_extract_subclass.step4;

import java.math.BigDecimal;

import pl.training.workshop.m5.s04_extract_subclass.ShipmentInfo;

/**
 * Krok 4: znacznik {@code carryIn} usunięty. Klient pytał o niego, żeby zdecydować o umówieniu terminu, więc
 * zamiast {@code isCarryIn()} jest {@link #needsDeliveryAppointment()} - metoda wyrażająca potrzebę klienta.
 * Sprawdzenie {@code instanceof CarryInShipment} u klienta przeniosłoby wiedzę o wariantach do niego.
 *
 * <p>Gdyby znacznik był zapisywany w bazie, zostałby kolumną rozróżniającą typ w odwzorowaniu hierarchii.
 */
public class Shipment implements ShipmentInfo {
    static final BigDecimal BASE_COST = new BigDecimal("15.00");
    static final BigDecimal HEAVY_SURCHARGE = new BigDecimal("10.00");
    static final BigDecimal FEE_PER_FLOOR = new BigDecimal("5.00");
    private static final BigDecimal HEAVY_KG = new BigDecimal("30");

    private final String address;
    private final BigDecimal weightKg;

    /**
     * Krok 1 (Replace Constructor with Factory Function): konstruktor zawsze tworzy obiekt swojej klasy, więc nie
     * zwróci podklasy. Klienci przechodzą na metody fabrykujące, a konstruktor przestaje być publiczny.
     */
    public static Shipment standard(String address, BigDecimal weightKg) {
        return new Shipment(address, weightKg);
    }

    public static Shipment carryIn(String address, BigDecimal weightKg, int floor) {
        return new CarryInShipment(address, weightKg, floor);
    }

    Shipment(String address, BigDecimal weightKg) {
        this.address = address;
        this.weightKg = weightKg;
    }

    public String address() {
        return address;
    }

    /** Czy kurier musi umówić z klientem termin dostawy. */
    public boolean needsDeliveryAppointment() {
        return false;
    }

    @Override
    public BigDecimal cost() {
        return isHeavy() ? BASE_COST.add(HEAVY_SURCHARGE) : BASE_COST;
    }

    @Override
    public String label() {
        return "Kurier: " + address;
    }

    @Override
    public boolean requiresTwoCouriers() {
        return false;
    }

    boolean isHeavy() {
        return weightKg.compareTo(HEAVY_KG) > 0;
    }
}
