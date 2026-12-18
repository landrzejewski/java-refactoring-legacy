package pl.training.exercises.m1.ex04_shipment_address.solution;

import java.util.Locale;

import pl.training.exercises.m1.ex04_shipment_address.ShipmentCreation;

/**
 * Rozwiązanie: Introduce Parameter Object. Stara sygnatura tylko buduje {@link Address} i deleguje.
 * Kolejność walidacji, kolejność dopłat i typ {@code double} bez zmian.
 */
public class ShipmentDesk implements ShipmentCreation {
    static final double BASE_COST = 12.99;
    static final double FREE_WEIGHT_KG = 5;
    static final double PER_EXTRA_KG = 1.5;
    static final double FRAGILE_SURCHARGE = 7;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShipmentDesk() {
    }

    @Override
    public String createShipment(String street, String city, String zip, boolean fragile, boolean express,
                                 double weight) {
        return createShipment(new Address(street, city, zip), fragile, express, weight);
    }

    public String createShipment(Address address, boolean fragile, boolean express, double weight) {
        if (weight <= 0) {
            throw new IllegalArgumentException("invalid weight: " + weight);
        }
        if (!address.zip().matches("\\d{2}-\\d{3}")) {
            throw new IllegalArgumentException("invalid zip: " + address.zip());
        }
        double cost = BASE_COST;
        if (weight > FREE_WEIGHT_KG) {
            cost += (weight - FREE_WEIGHT_KG) * PER_EXTRA_KG;
        }
        if (fragile) {
            cost += FRAGILE_SURCHARGE;
        }
        if (express) {
            cost *= 2; // express podwaja koszt RAZEM z dopłatą za kruche
        }
        return address.street() + "\n" + address.zip() + " " + address.city().toUpperCase(Locale.ROOT) + "\n"
                + String.format(Locale.ROOT, "%.2f", cost) + (fragile ? "\nOSTROŻNIE" : "");
    }
}
