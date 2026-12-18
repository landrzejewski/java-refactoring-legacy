package pl.training.exercises.m4.ex06_shipment_address.solution;

import pl.training.exercises.m4.ex06_shipment_address.ShipmentView;

/**
 * Rozwiązanie: cztery pola {@code recipient...} zastąpił {@link Address}. Gettery zostały dla
 * dotychczasowych klientów, a {@code address()} wystawia niezmienny obiekt wartości.
 */
public class Shipment implements ShipmentView {
    private final String id;
    private final String recipientName;
    private final Address address;

    public Shipment(String id, String recipientName, String recipientStreet, String recipientCity,
            String recipientPostalCode, String recipientCountry) {
        this.id = id;
        this.recipientName = recipientName;
        this.address = new Address(recipientStreet, recipientCity, recipientPostalCode, recipientCountry);
    }

    public String id() {
        return id;
    }

    public Address address() {
        return address;
    }

    @Override
    public String recipientStreet() {
        return address.street();
    }

    @Override
    public String recipientCity() {
        return address.city();
    }

    @Override
    public String recipientPostalCode() {
        return address.postalCode();
    }

    @Override
    public String recipientCountry() {
        return address.country();
    }

    @Override
    public String label() {
        return recipientName + "\n" + address.labelLines();
    }
}
