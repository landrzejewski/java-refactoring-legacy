package pl.training.exercises.m4.ex06_shipment_address.start;

import pl.training.exercises.m4.ex06_shipment_address.ShipmentView;

/** Przesyłka. Tu pracujesz. Nie zmieniaj konstruktora - używają go testy. */
public class Shipment implements ShipmentView {
    private final String id;
    private final String recipientName;
    private final String recipientStreet;
    private final String recipientCity;
    private final String recipientPostalCode;
    private final String recipientCountry;

    public Shipment(String id, String recipientName, String recipientStreet, String recipientCity,
            String recipientPostalCode, String recipientCountry) {
        this.id = id;
        this.recipientName = recipientName;
        this.recipientStreet = recipientStreet;
        this.recipientCity = recipientCity;
        this.recipientPostalCode = recipientPostalCode;
        this.recipientCountry = recipientCountry;
    }

    public String id() {
        return id;
    }

    @Override
    public String recipientStreet() {
        return recipientStreet;
    }

    @Override
    public String recipientCity() {
        return recipientCity;
    }

    @Override
    public String recipientPostalCode() {
        return recipientPostalCode;
    }

    @Override
    public String recipientCountry() {
        return recipientCountry;
    }

    @Override
    public String label() {
        return recipientName + "\n" + recipientStreet + "\n" + recipientPostalCode + " " + recipientCity
                + ("PL".equalsIgnoreCase(recipientCountry) ? "" : ", " + recipientCountry.toUpperCase());
    }
}
