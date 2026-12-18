package pl.training.exercises.m6.ex14_shipping_zones_singleton.start;

import java.math.BigDecimal;

import pl.training.exercises.m6.ex14_shipping_zones_singleton.ShippingQuote;

/**
 * Kalkulator kosztu wysyłki. Koszyk tworzy nowy kalkulator przy każdym przeliczeniu, a każdy kalkulator
 * wczytuje tabelę stref od nowa. Profilowanie pokazało, że to najdroższa część przeliczenia koszyka.
 */
public class ShippingCostCalculator implements ShippingQuote {
    private final ShippingZoneTable table;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShippingCostCalculator() {
        this.table = new ShippingZoneTable();
    }

    @Override
    public BigDecimal cost(String postalCode) {
        return table.priceFor(table.zoneFor(postalCode));
    }

    @Override
    public void freeShippingTo(String zone) {
        table.setPrice(zone, new BigDecimal("0.00"));
    }
}
