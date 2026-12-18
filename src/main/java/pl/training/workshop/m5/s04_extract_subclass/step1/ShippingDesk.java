package pl.training.workshop.m5.s04_extract_subclass.step1;

import java.math.BigDecimal;

import pl.training.workshop.m5.s04_extract_subclass.ShipmentInfo;
import pl.training.workshop.m5.s04_extract_subclass.ShippingDeskOperations;

/** Formularz dostawy w koszyku. Od kroku 1 tworzy przesyłki przez metody fabrykujące {@code Shipment}. */
public class ShippingDesk implements ShippingDeskOperations {

    @Override
    public ShipmentInfo create(String address, BigDecimal weightKg, boolean carryIn, Integer floor) {
        if (carryIn) {
            return Shipment.carryIn(address, weightKg, floor);
        }
        return Shipment.standard(address, weightKg);
    }
}
