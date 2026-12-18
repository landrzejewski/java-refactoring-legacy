package pl.training.exercises.m9.ex05_carrier_acl.start;

import java.time.LocalDate;
import java.util.Optional;

import pl.training.exercises.m9.ex05_carrier_acl.CarrierEvent;
import pl.training.exercises.m9.ex05_carrier_acl.ShippingOperations;

/**
 * Start: moduł wysyłki jest konformistą - kody przewoźnika krążą po wszystkich jego klasach.
 * Punkt wejścia używany przez testy - nie zmieniaj konstruktora ani sygnatur metod kontraktu.
 */
public class ShippingDesk implements ShippingOperations {
    private final ShipmentService shipments = new ShipmentService();
    private final CustomerMessages messages = new CustomerMessages();
    private final ReturnPolicy returns = new ReturnPolicy();

    public ShippingDesk() {
    }

    @Override
    public void ship(String orderId, String parcelRef) {
        shipments.register(orderId, parcelRef);
    }

    @Override
    public void onCarrierEvent(CarrierEvent event) {
        shipments.record(event);
    }

    @Override
    public String customerMessage(String orderId) {
        return messages.messageFor(shipments.lastEvent(orderId));
    }

    @Override
    public boolean isDelivered(String orderId) {
        return shipments.isDelivered(orderId);
    }

    @Override
    public Optional<LocalDate> returnDeadline(String orderId) {
        return returns.deadline(shipments.lastEvent(orderId));
    }
}
