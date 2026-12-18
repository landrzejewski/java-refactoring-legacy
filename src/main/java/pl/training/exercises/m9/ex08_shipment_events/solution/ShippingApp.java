package pl.training.exercises.m9.ex08_shipment_events.solution;

import java.time.Clock;

import pl.training.exercises.m9.ex08_shipment_events.Database;
import pl.training.exercises.m9.ex08_shipment_events.Mailer;
import pl.training.exercises.m9.ex08_shipment_events.Shipments;
import pl.training.exercises.m9.ex08_shipment_events.solution.events.DomainEvents;
import pl.training.exercises.m9.ex08_shipment_events.solution.events.Inbox;
import pl.training.exercises.m9.ex08_shipment_events.solution.events.Outbox;
import pl.training.exercises.m9.ex08_shipment_events.solution.events.OutboxRelay;
import pl.training.exercises.m9.ex08_shipment_events.solution.notifications.Notifications;
import pl.training.exercises.m9.ex08_shipment_events.solution.orders.OrderTracking;
import pl.training.exercises.m9.ex08_shipment_events.solution.shipping.ShipmentDispatched;
import pl.training.exercises.m9.ex08_shipment_events.solution.shipping.Shipping;

/** Rozwiązanie: wysyłka publikuje zdarzenie, odbiorcy rejestrują się tutaj. Nie zmieniaj sygnatury konstruktora. */
public class ShippingApp implements Shipments {
    private final Shipping shipping;
    private final OrderTracking tracking;
    private final OutboxRelay relay;

    public ShippingApp(Database db, Mailer mailer, Clock clock) {
        DomainEvents events = new DomainEvents();
        Outbox outbox = new Outbox(db);
        Inbox inbox = new Inbox(db);
        this.relay = new OutboxRelay(db, outbox, events);
        this.shipping = new Shipping(db, outbox, clock);
        this.tracking = new OrderTracking(db, inbox);
        Notifications notifications = new Notifications(db, inbox, mailer);
        events.subscribe(ShipmentDispatched.class, notifications::on);
        events.subscribe(ShipmentDispatched.class, tracking::on);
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
        relay.deliverPending();
    }

    @Override
    public String shipmentStatus(String shipmentId) {
        return shipping.statusOf(shipmentId);
    }

    @Override
    public String orderTracking(String orderId) {
        return tracking.statusOf(orderId);
    }
}
