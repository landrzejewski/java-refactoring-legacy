package pl.training.workshop.m2.s02_two_hats.start;

import java.math.BigDecimal;
import java.util.Properties;

import pl.training.workshop.m2.s02_two_hats.CarrierConfiguration;
import pl.training.workshop.m2.s02_two_hats.Shipping;
import pl.training.workshop.m2.s02_two_hats.TrackingLinks;

/**
 * Start: koszty dostawy w jednej instrukcji switch na napisach, liczby wpisane wprost w kod.
 *
 * <p>Zadanie zespołu: dodać przewoźnika PARCEL_LOCKER (paczkomat, 8.99, darmowy powyżej 200 zł). Najpierw
 * kapelusz refaktoryzacji (miejsce na nową gałąź), potem kapelusz funkcji (czerwony test, gałąź), potem
 * znowu refaktoryzacja (porządki). Nigdy dwa kapelusze naraz (slajd 2.2).
 */
public class ShippingCostCalculator implements Shipping {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShippingCostCalculator() {
    }

    @Override
    public BigDecimal cost(String carrier, BigDecimal orderValue, double weightKg) {
        switch (carrier) {
            case "COURIER":
                if (orderValue.compareTo(new BigDecimal("300.00")) >= 0) {
                    return new BigDecimal("0.00");
                }
                int kg = (int) weightKg;
                BigDecimal c = new BigDecimal("14.99");
                if (kg > 5) {
                    c = c.add(new BigDecimal("2.00").multiply(BigDecimal.valueOf(kg - 5)));
                }
                return c;
            case "EXPRESS":
                BigDecimal e = new BigDecimal("29.99");
                if (weightKg > 10) {
                    e = e.add(new BigDecimal("10.00"));
                }
                return e;
            case "PICKUP_POINT":
                if (orderValue.compareTo(new BigDecimal("150.00")) >= 0) {
                    return new BigDecimal("0.00");
                }
                return new BigDecimal("9.99");
            default:
                throw new IllegalArgumentException("Unknown carrier: " + carrier);
        }
    }

    @Override
    public String trackingUrl(String carrier, String parcelNumber) {
        Properties config = CarrierConfiguration.load();
        String className = config.getProperty(carrier);
        if (className == null) {
            throw new IllegalArgumentException("Unknown carrier: " + carrier);
        }
        try {
            Object links = Class.forName(getClass().getPackageName() + "." + className)
                    .getDeclaredConstructor().newInstance();
            return ((TrackingLinks) links).url(parcelNumber);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot create tracking links " + className, e);
        }
    }
}
