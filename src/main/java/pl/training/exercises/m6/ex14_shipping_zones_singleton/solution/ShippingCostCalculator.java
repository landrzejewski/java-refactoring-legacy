package pl.training.exercises.m6.ex14_shipping_zones_singleton.solution;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import pl.training.exercises.m6.ex14_shipping_zones_singleton.ShippingQuote;
import pl.training.exercises.m6.ex14_shipping_zones_singleton.ShippingZones;

/**
 * Rozwiązanie: kalkulator dostaje tabelę stref przez konstruktor. Stary konstruktor podaje wspólną instancję,
 * więc dotychczasowi klienci się nie zmieniają, a test może podać własne strefy.
 */
public class ShippingCostCalculator implements ShippingQuote {
    private final ShippingZones zones;
    private final Set<String> freeZones = new HashSet<>(); // stan TEGO koszyka - nie należy do współdzielonej tabeli

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShippingCostCalculator() {
        this(ShippingZoneTable.INSTANCE);
    }

    public ShippingCostCalculator(ShippingZones zones) {
        this.zones = Objects.requireNonNull(zones);
    }

    @Override
    public BigDecimal cost(String postalCode) {
        String zone = zones.zoneFor(postalCode);
        return freeZones.contains(zone) ? new BigDecimal("0.00") : zones.priceFor(zone);
    }

    @Override
    public void freeShippingTo(String zone) {
        freeZones.add(zone);
    }
}
