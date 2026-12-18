package pl.training.exercises.m6.ex14_shipping_zones_singleton.start;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Tabela stref wysyłki. Konstruktor parsuje cały plik stref (tu: stała tekstowa zamiast pliku z dysku).
 * Na produkcji to kilka tysięcy linii i kilkadziesiąt milisekund przy każdym koszyku.
 */
class ShippingZoneTable {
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

    private final Map<String, String> zoneByPrefix = new HashMap<>();
    private final Map<String, BigDecimal> priceByZone = new HashMap<>();

    ShippingZoneTable() {
        LoadCounter.loaded();
        ZONES_CSV.lines().skip(1).forEach(line -> {
            String[] cols = line.split(";");
            zoneByPrefix.put(cols[0], cols[1]);
            priceByZone.put(cols[1], new BigDecimal(cols[2]));
        });
    }

    String zoneFor(String postalCode) {
        if (postalCode == null || postalCode.isEmpty()) {
            throw new IllegalArgumentException("malformed postal code: " + postalCode);
        }
        String zone = zoneByPrefix.get(postalCode.substring(0, 1));
        if (zone == null) {
            throw new IllegalArgumentException("no shipping zone for postal code " + postalCode);
        }
        return zone;
    }

    BigDecimal priceFor(String zone) {
        return priceByZone.get(zone);
    }

    /** Używane przez promocję w koszyku: zmienia cenę strefy w TEJ tabeli. */
    void setPrice(String zone, BigDecimal price) {
        priceByZone.put(zone, price);
    }
}
