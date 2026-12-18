package pl.training.exercises.m9.ex08_shipment_events.start;

import java.time.Clock;

import pl.training.exercises.m9.ex08_shipment_events.Database;
import pl.training.exercises.m9.ex08_shipment_events.Mailer;
import pl.training.exercises.m9.ex08_shipment_events.Shipments;
import pl.training.exercises.m9.ex08_shipment_events.start.notifications.Notifications;
import pl.training.exercises.m9.ex08_shipment_events.start.orders.OrderTracking;
import pl.training.exercises.m9.ex08_shipment_events.start.shipping.Shipping;

/** Składa moduły. Punkt wejścia używany przez testy - nie zmieniaj sygnatury konstruktora. */
public class ShippingApp implements Shipments {
    private final Shipping shipping;
    private final OrderTracking tracking;

    public ShippingApp(Database db, Mailer mailer, Clock clock) {
        this.shipping = new Shipping(db, new Notifications(mailer));
        this.tracking = new OrderTracking(db, shipping);
        shipping.setTracking(tracking);
    }

    @Override
    public void createShipment(String shipmentId, String orderId, String customerId) {
        shipping.create(shipmentId, orderId, customerId);
    }

    @Override
    public void dispatch(String shipmentId, String trackingNumber) {
        shipping.dispatch(shipmentId, trackingNumber);
    }

    @Override
    public void deliverPendingEvents() {
        // brak skrzynki nadawczej: wszystko dzieje się od razu w dispatch()
    }

    @Override
    public String shipmentStatus(String shipmentId) {
        return shipping.find(shipmentId).status();
    }

    @Override
    public String orderTracking(String orderId) {
        return tracking.statusOf(orderId);
    }
}
