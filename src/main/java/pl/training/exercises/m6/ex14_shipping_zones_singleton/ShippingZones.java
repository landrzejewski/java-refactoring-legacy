package pl.training.exercises.m6.ex14_shipping_zones_singleton;

import java.math.BigDecimal;

/** Tabela stref wysyłki widziana przez kalkulator. Kontrakt - nie zmieniaj. */
public interface ShippingZones {
    String zoneFor(String postalCode);

    BigDecimal priceFor(String zone);
}
