package pl.training.exercises.m6.ex14_shipping_zones_singleton.solution;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import pl.training.exercises.m6.ex14_shipping_zones_singleton.ShippingZones;

/**
 * Rozwiązanie: Limit Instantiation with Singleton. Jednoelementowy enum (Bloch): maszyna wirtualna wczytuje
 * tabelę raz, leniwie i bezpiecznie wątkowo - jeden raz na ClassLoader, nie na proces.
 *
 * <p>Warunek bezpieczeństwa: obiekt jest NIEZMIENNY. Metoda {@code setPrice} zniknęła, a promocja przeszła
 * do kalkulatora. Inaczej promocja jednego koszyka zmieniłaby ceny wszystkim.
 */
public enum ShippingZoneTable implements ShippingZones {
    INSTANCE;

    static final String ZONES_CSV = """
            prefix;zone;price
            0;A;9.99
            1;A;9.99
            2;A;9.99
            3;A;9.99
            4;B;12.99
            5;B;12.99
            6;B;12.99
            7;C;14.99
            8;C;14.99
            """;

    private final Map<String, String> zoneByPrefix;
    private final Map<String, BigDecimal> priceByZone;

    ShippingZoneTable() {
        LoadCounter.loaded();
        Map<String, String> zones = new HashMap<>();
        Map<String, BigDecimal> prices = new HashMap<>();
        ZONES_CSV.lines().skip(1).forEach(line -> {
            String[] cols = line.split(";");
            zones.put(cols[0], cols[1]);
            prices.put(cols[1], new BigDecimal(cols[2]));
        });
        this.zoneByPrefix = Map.copyOf(zones);
        this.priceByZone = Map.copyOf(prices);
    }

    @Override
    public String zoneFor(String postalCode) {
        if (postalCode == null || postalCode.isEmpty()) {
            throw new IllegalArgumentException("malformed postal code: " + postalCode);
        }
        String zone = zoneByPrefix.get(postalCode.substring(0, 1));
        if (zone == null) {
            throw new IllegalArgumentException("no shipping zone for postal code " + postalCode);
        }
        return zone;
    }

    @Override
    public BigDecimal priceFor(String zone) {
        return priceByZone.get(zone);
    }
}
