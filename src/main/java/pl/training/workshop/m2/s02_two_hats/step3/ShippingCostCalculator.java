package pl.training.workshop.m2.s02_two_hats.step3;

import java.math.BigDecimal;
import java.util.Properties;

import pl.training.workshop.m2.s02_two_hats.CarrierConfiguration;
import pl.training.workshop.m2.s02_two_hats.Shipping;
import pl.training.workshop.m2.s02_two_hats.TrackingLinks;

/**
 * Krok 3 (kapelusz refaktoryzacji): porządki po kroku 2.
 *
 * <p>Gałąź PARCEL_LOCKER trafia do switch i do własnej metody, jak pozostali przewoźnicy, a liczby do stałych.
 * Testy z kroku 2 (także test nowej funkcji) przechodzą bez zmian. Próg paczkomatu jest OSTRY
 * ({@code > 200}), w przeciwieństwie do kuriera i punktu odbioru ({@code >= }) - porządki nie mogą go
 * „ujednolicić”, bo to zmiana zachowania.
 *
 * <p>Znany błąd obcinania wagi kuriera nadal jest zapisany w {@code knownBug_weightTruncated}.
 */
public class ShippingCostCalculator implements Shipping {
    static final String COURIER = "COURIER";
    static final String EXPRESS = "EXPRESS";
    static final String PICKUP_POINT = "PICKUP_POINT";
    static final String PARCEL_LOCKER = "PARCEL_LOCKER";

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
    private static final BigDecimal PARCEL_LOCKER_BASE = new BigDecimal("8.99");
    private static final BigDecimal PARCEL_LOCKER_FREE_ABOVE = new BigDecimal("200.00");

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShippingCostCalculator() {
    }

    @Override
    public BigDecimal cost(String carrier, BigDecimal orderValue, double weightKg) {
        switch (carrier) {
            case COURIER:
                return courierCost(orderValue, weightKg);
            case EXPRESS:
                return expressCost(weightKg);
            case PICKUP_POINT:
                return pickupPointCost(orderValue);
            case PARCEL_LOCKER:
                return parcelLockerCost(orderValue);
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

    private BigDecimal parcelLockerCost(BigDecimal orderValue) {
        if (orderValue.compareTo(PARCEL_LOCKER_FREE_ABOVE) > 0) {
            return FREE;
        }
        return PARCEL_LOCKER_BASE;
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
