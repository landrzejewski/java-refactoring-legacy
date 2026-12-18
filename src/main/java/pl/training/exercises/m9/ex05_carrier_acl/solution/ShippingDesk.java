package pl.training.exercises.m9.ex05_carrier_acl.solution;

import java.time.LocalDate;
import java.util.Optional;

import pl.training.exercises.m9.ex05_carrier_acl.CarrierEvent;
import pl.training.exercises.m9.ex05_carrier_acl.ShippingOperations;

/**
 * Rozwiązanie: model przewoźnika zna tylko {@link CarrierTranslator}; reszta modułu pracuje na {@link ShipmentStatus}.
 * Punkt wejścia używany przez testy - nie zmieniaj konstruktora ani sygnatur metod kontraktu.
 */
public class ShippingDesk implements ShippingOperations {
    private final CarrierTranslator translator = new CarrierTranslator();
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
        shipments.record(translator.translate(event));
    }

    @Override
    public String customerMessage(String orderId) {
        return messages.messageFor(shipments.lastUpdate(orderId));
    }

    @Override
    public boolean isDelivered(String orderId) {
        return shipments.isDelivered(orderId);
    }

    @Override
    public Optional<LocalDate> returnDeadline(String orderId) {
        return returns.deadline(shipments.lastUpdate(orderId));
    }
}
