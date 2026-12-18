package pl.training.workshop.m2.s02_two_hats.step2;

import java.math.BigDecimal;
import java.util.Properties;

import pl.training.workshop.m2.s02_two_hats.CarrierConfiguration;
import pl.training.workshop.m2.s02_two_hats.Shipping;
import pl.training.workshop.m2.s02_two_hats.TrackingLinks;

/**
 * Krok 2 (kapelusz funkcji): przewoźnik PARCEL_LOCKER - 8.99, darmowy powyżej 200 zł.
 *
 * <p>To już NIE jest refaktoryzacja: zmienia się zachowanie (wcześniej PARCEL_LOCKER dawał
 * „Unknown carrier”). Najpierw powstał test nowego wymagania i nie przechodził (czerwony), potem ten kod.
 * Kod jest celowo „najprostszy, żeby test przeszedł”: warunek przed instrukcją switch i liczby wprost.
 * Porządki to osobny krok w kapeluszu refaktoryzacji (krok 3).
 */
public class ShippingCostCalculator implements Shipping {
    static final String COURIER = "COURIER";
    static final String EXPRESS = "EXPRESS";
    static final String PICKUP_POINT = "PICKUP_POINT";

    private static final BigDecimal FREE = new BigDecimal("0.00");
    private static final BigDecimal COURIER_BASE = new BigDecimal("14.99");
    private static final BigDecimal COURIER_FREE_FROM = new BigDecimal("300.00");
    private static final BigDecimal COURIER_PER_EXTRA_KG = new BigDecimal("2.00");
    private static final int COURIER_INCLUDED_KG = 5;
    private static final BigDecimal EXPRESS_BASE = new BigDecimal("29.99");
    private static final BigDecimal EXPRESS_HEAVY_SURCHARGE = new BigDecimal("10.00");
    private static final double EXPRESS_HEAVY_ABOVE_KG = 10;
    private static final BigDecimal PICKUP_POINT_BASE = new BigDecimal("9.99");
    private static final BigDecimal PICKUP_POINT_FREE_FROM = new BigDecimal("150.00");

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShippingCostCalculator() {
    }

    @Override
    public BigDecimal cost(String carrier, BigDecimal orderValue, double weightKg) {
        if (carrier.equals("PARCEL_LOCKER")) {
            if (orderValue.compareTo(new BigDecimal("200.00")) > 0) {
                return FREE;
            }
            return new BigDecimal("8.99");
        }
        switch (carrier) {
            case COURIER:
                return courierCost(orderValue, weightKg);
            case EXPRESS:
                return expressCost(weightKg);
            case PICKUP_POINT:
                return pickupPointCost(orderValue);
            default:
                throw new IllegalArgumentException("Unknown carrier: " + carrier);
        }
    }

    private BigDecimal courierCost(BigDecimal orderValue, double weightKg) {
        if (orderValue.compareTo(COURIER_FREE_FROM) >= 0) {
            return FREE;
        }
        // ZNANY BŁĄD (zgłoszony, nie naprawiany w refaktoryzacji): rzutowanie obcina wagę, 6.7 kg liczy się jak 6 kg
        int kg = (int) weightKg;
        BigDecimal cost = COURIER_BASE;
        if (kg > COURIER_INCLUDED_KG) {
            cost = cost.add(COURIER_PER_EXTRA_KG.multiply(BigDecimal.valueOf(kg - COURIER_INCLUDED_KG)));
        }
        return cost;
    }

    private BigDecimal expressCost(double weightKg) {
        BigDecimal cost = EXPRESS_BASE;
        if (weightKg > EXPRESS_HEAVY_ABOVE_KG) {
            cost = cost.add(EXPRESS_HEAVY_SURCHARGE);
        }
        return cost;
    }

    private BigDecimal pickupPointCost(BigDecimal orderValue) {
        if (orderValue.compareTo(PICKUP_POINT_FREE_FROM) >= 0) {
            return FREE;
        }
        return PICKUP_POINT_BASE;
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
