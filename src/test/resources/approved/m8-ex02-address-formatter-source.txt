package pl.training.exercises.m8.ex02_shipping_label;

import java.util.List;

/**
 * Formatowanie adresu - WŁASNOŚĆ ZESPOŁU LOGISTYKA, używane też przez faktury i zwroty.
 * Nie zmieniaj w ramach zadań innych zespołów: zmiana idzie przez zgłoszenie do właściciela.
 */
public final class AddressFormatter {
    private AddressFormatter() {
    }

    public static List<String> lines(Address address) {
        return List.of(address.street(), address.postalCode() + " " + address.city());
    }
}
