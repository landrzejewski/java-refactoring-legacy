package pl.training.exercises.m1.ex04_shipment_address.start;

import java.util.Locale;

import pl.training.exercises.m1.ex04_shipment_address.ShipmentCreation;

/**
 * Tworzenie przesyłki: walidacja, koszt i treść etykiety. Tu pracujesz; nie zmieniaj tylko konstruktora
 * i starej sygnatury {@code createShipment} (używają jej testy i klienci spoza ćwiczenia).
 */
public class ShipmentDesk implements ShipmentCreation {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShipmentDesk() {
    }

    @Override
    public String createShipment(String street, String city, String zip, boolean fragile, boolean express,
                                 double weight) {
        if (weight <= 0) {
            throw new IllegalArgumentException("invalid weight: " + weight);
        }
        if (!zip.matches("\\d{2}-\\d{3}")) {
            throw new IllegalArgumentException("invalid zip: " + zip);
        }
        double cost = 12.99;
        if (weight > 5) {
            cost += (weight - 5) * 1.5;
        }
        if (fragile) {
            cost += 7;
        }
        if (express) {
            cost *= 2;
        }
        return street + "\n" + zip + " " + city.toUpperCase(Locale.ROOT) + "\n"
                + String.format(Locale.ROOT, "%.2f", cost) + (fragile ? "\nOSTROŻNIE" : "");
    }
}
