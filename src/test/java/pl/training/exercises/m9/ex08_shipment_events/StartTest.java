package pl.training.exercises.m9.ex08_shipment_events;

import java.time.Clock;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/ex08 start")
final class StartTest extends ShipmentEventsContractTest {
    @Override
    protected Shipments newShipments(Database db, Mailer mailer, Clock clock) {
        return new pl.training.exercises.m9.ex08_shipment_events.start.ShippingApp(db, mailer, clock);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m9.ex08_shipment_events.start";
    }
}
