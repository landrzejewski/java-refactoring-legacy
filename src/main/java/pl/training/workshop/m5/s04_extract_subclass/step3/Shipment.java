package pl.training.workshop.m5.s04_extract_subclass.step3;

import java.math.BigDecimal;

import pl.training.workshop.m5.s04_extract_subclass.ShipmentInfo;

/**
 * Krok 3: pole {@code floor} i gałęzie warunków na znaczniku przeniesione do {@link CarryInShipment}
 * (Push Down Field / Method, punkt 5.2). W klasie bazowej zostaje to, co wspólne dla każdej przesyłki.
 * Znacznik {@code carryIn} jeszcze istnieje, bo pyta o niego {@code CourierDispatcher}.
 */
public class Shipment implements ShipmentInfo {
    static final BigDecimal BASE_COST = new BigDecimal("15.00");
    static final BigDecimal HEAVY_SURCHARGE = new BigDecimal("10.00");
    static final BigDecimal FEE_PER_FLOOR = new BigDecimal("5.00");
    private static final BigDecimal HEAVY_KG = new BigDecimal("30");

    private final String address;
    private final BigDecimal weightKg;
    private final boolean carryIn;

    /**
     * Krok 1 (Replace Constructor with Factory Function): konstruktor zawsze tworzy obiekt swojej klasy, więc nie
     * zwróci podklasy. Klienci przechodzą na metody fabrykujące, a konstruktor przestaje być publiczny.
     */
    public static Shipment standard(String address, BigDecimal weightKg) {
        return new Shipment(address, weightKg, false);
    }

    public static Shipment carryIn(String address, BigDecimal weightKg, int floor) {
        return new CarryInShipment(address, weightKg, floor);
    }

    Shipment(String address, BigDecimal weightKg, boolean carryIn) {
        this.address = address;
        this.weightKg = weightKg;
        this.carryIn = carryIn;
    }

    public String address() {
        return address;
    }

    public boolean isCarryIn() {
        return carryIn;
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
