package pl.training.workshop.m5.s04_extract_subclass.start;

import java.math.BigDecimal;

import pl.training.workshop.m5.s04_extract_subclass.ShipmentInfo;
import pl.training.workshop.m5.s04_extract_subclass.ShippingDeskOperations;

/** Formularz dostawy w koszyku: klient konstruktora {@code Shipment}. */
public class ShippingDesk implements ShippingDeskOperations {

    @Override
    public ShipmentInfo create(String address, BigDecimal weightKg, boolean carryIn, Integer floor) {
        return new Shipment(address, weightKg, carryIn, floor);
    }
}
