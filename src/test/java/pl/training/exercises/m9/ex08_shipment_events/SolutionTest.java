package pl.training.exercises.m9.ex08_shipment_events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("m9/ex08 solution")
final class SolutionTest extends ShipmentEventsContractTest {
    @Override
    protected Shipments newShipments(Database db, Mailer mailer, Clock clock) {
        return new pl.training.exercises.m9.ex08_shipment_events.solution.ShippingApp(db, mailer, clock);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m9.ex08_shipment_events.solution";
    }

    @Override
    protected boolean publishesEvents() {
        return true;
    }

    /** Przekaźnik pada po dostarczeniu, a przed oznaczeniem: co najmniej raz plus deduplikacja daje skutki raz. */
    @Test
    @DisplayName("ponowne dostarczenie po awarii przekaźnika: jeden e-mail, jeden numer w statusie zamówienia")
    void redeliveryIsIdempotent() {
        shipments.dispatch("S1", "TRK-1");
        db.failNextCommit("outbox.markDelivered");
        assertThrows(IllegalStateException.class, shipments::deliverPendingEvents);
        shipments.deliverPendingEvents();

        assertEquals(List.of(MAIL), log.events());
        assertEquals("W DRODZE: TRK-1", shipments.orderTracking("Z1"));
    }
}
