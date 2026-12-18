package pl.training.workshop.m5.s04_extract_subclass.step2;

import java.math.BigDecimal;

import pl.training.workshop.m5.s04_extract_subclass.ShipmentInfo;

/**
 * Start: przesyłka kurierska z opcjonalnym wniesieniem na piętro. Wariant zapisuje pole znacznikowe
 * {@code carryIn}, a {@code floor} ma wartość tylko przy wniesieniu ({@code null} w pozostałych obiektach).
 * Każda metoda zależna od wariantu sprawdza znacznik.
 */
public class Shipment implements ShipmentInfo {
    static final BigDecimal BASE_COST = new BigDecimal("15.00");
    static final BigDecimal HEAVY_SURCHARGE = new BigDecimal("10.00");
    static final BigDecimal FEE_PER_FLOOR = new BigDecimal("5.00");
    private static final BigDecimal HEAVY_KG = new BigDecimal("30");

    private final String address;
    private final BigDecimal weightKg;
    private final boolean carryIn;
    private final Integer floor;

    /**
     * Krok 1 (Replace Constructor with Factory Function): konstruktor zawsze tworzy obiekt swojej klasy, więc nie
     * zwróci podklasy. Klienci przechodzą na metody fabrykujące, a konstruktor przestaje być publiczny.
     */
    public static Shipment standard(String address, BigDecimal weightKg) {
        return new Shipment(address, weightKg, false, null);
    }

    public static Shipment carryIn(String address, BigDecimal weightKg, int floor) {
        return new CarryInShipment(address, weightKg, floor);
    }

    Shipment(String address, BigDecimal weightKg, boolean carryIn, Integer floor) {
        this.address = address;
        this.weightKg = weightKg;
        this.carryIn = carryIn;
        this.floor = floor;
    }

    public String address() {
        return address;
    }

    public boolean isCarryIn() {
        return carryIn;
    }

    @Override
    public BigDecimal cost() {
        BigDecimal cost = isHeavy() ? BASE_COST.add(HEAVY_SURCHARGE) : BASE_COST;
        if (carryIn) {
            cost = cost.add(FEE_PER_FLOOR.multiply(BigDecimal.valueOf(floor)));
        }
        return cost;
    }

    @Override
    public String label() {
        String label = "Kurier: " + address;
        if (carryIn) {
            label += " (wniesienie, piętro " + floor + ")";
        }
        return label;
    }

    @Override
    public boolean requiresTwoCouriers() {
        return carryIn && floor > 3 && isHeavy();
    }

    private boolean isHeavy() {
        return weightKg.compareTo(HEAVY_KG) > 0;
    }
}
