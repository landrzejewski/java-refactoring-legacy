package pl.training.exercises.m9.ex08_shipment_events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;
import pl.training.support.SourceDependencies;

/**
 * Nadanie paczki S1 do zamówienia Z1 Anny i reakcje modułów: e-mail do klienta i projekcja statusu zamówienia.
 * Hook {@link #publishesEvents()} opisuje świadomą zmianę zachowania przy awariach: w rozwiązaniu nadanie paczki
 * nie zależy od powiadomień ani od projekcji.
 */
abstract class ShipmentEventsContractTest {
    protected static final String MAIL = "mail anna: Paczka do zamówienia Z1 w drodze: TRK-1";

    protected final Database db = new Database();
    protected final EventLog log = new EventLog();
    protected Shipments shipments;
    protected boolean mailerDown;

    private final Mailer mailer = (to, text) -> {
        if (mailerDown) {
            throw new IllegalStateException("mail server unavailable");
        }
        log.record("mail " + to + ": " + text);
    };

    /** Hook wariantu: punkt wejścia (konstruktor {@code ShippingApp}). */
    protected abstract Shipments newShipments(Database db, Mailer mailer, Clock clock);

    protected abstract String variantPackage();

    /** W rozwiązaniu: wysyłka publikuje ShipmentDispatched przez skrzynkę nadawczą. */
    protected boolean publishesEvents() {
        return false;
    }

    @BeforeEach
    void createShipment() {
        shipments = newShipments(db, mailer,
                Clock.fixed(Instant.parse("2026-12-18T10:00:00Z"), ZoneOffset.UTC));
        shipments.createShipment("S1", "Z1", "anna");
    }

    @Test
    @DisplayName("nadanie paczki: status, jeden e-mail i numer przesyłki w statusie zamówienia")
    void dispatchNotifiesAndUpdatesTracking() {
        shipments.dispatch("S1", "TRK-1");
        shipments.deliverPendingEvents();
        shipments.deliverPendingEvents();

        assertEquals("DISPATCHED", shipments.shipmentStatus("S1"));
        assertEquals(List.of(MAIL), log.events());
        assertEquals("W DRODZE: TRK-1", shipments.orderTracking("Z1"));
    }

    @Test
    @DisplayName("wycofane nadanie nie zostawia ani statusu, ani zdarzenia w skrzynce")
    void rolledBackDispatchLeavesNothing() {
        db.failNextCommit("shipping.dispatch");
        assertThrows(IllegalStateException.class, () -> shipments.dispatch("S1", "TRK-1"));
        shipments.deliverPendingEvents();

        assertEquals("CREATED", shipments.shipmentStatus("S1"));
        assertTrue(db.table("outbox").isEmpty());
        assertEquals(List.of(), log.events());
        assertEquals("OCZEKUJE", shipments.orderTracking("Z1"));
    }

    @Nested
    @DisplayName("awarie odbiorców")
    class ReceiverFailures {
        @Test
        @DisplayName("awaria poczty: w start nadanie pada, a status zamówienia zostaje bez numeru; w rozwiązaniu ponowienie")
        void mailServerDown() {
            mailerDown = true;
            if (publishesEvents()) {
                shipments.dispatch("S1", "TRK-1");
                shipments.deliverPendingEvents(); // poczta leży: zdarzenie zostaje w skrzynce
                mailerDown = false;
                shipments.deliverPendingEvents();
                assertEquals(List.of(MAIL), log.events());
                assertEquals("W DRODZE: TRK-1", shipments.orderTracking("Z1"));
            } else {
                assertThrows(IllegalStateException.class, () -> shipments.dispatch("S1", "TRK-1"));
                assertEquals("DISPATCHED", shipments.shipmentStatus("S1")); // paczka nadana, magazyn dostał błąd
                assertEquals("OCZEKUJE", shipments.orderTracking("Z1"));
            }
        }

        /**
         * Projekcja pada po wysłaniu e-maila. Ponowne dostarczenie zdarzenia trafia znowu do powiadomień - łapie
         * odbiorcę bez skrzynki odbiorczej (drugi e-mail do klienta).
         */
        @Test
        @DisplayName("awaria projekcji po wysłaniu e-maila: ponowienie nie wysyła drugiego e-maila")
        void trackingFailureDoesNotDuplicateMail() {
            db.failNextCommit("orders.tracking");
            if (publishesEvents()) {
                shipments.dispatch("S1", "TRK-1");
                shipments.deliverPendingEvents();
                assertEquals("OCZEKUJE", shipments.orderTracking("Z1"));
                shipments.deliverPendingEvents();
                assertEquals("W DRODZE: TRK-1", shipments.orderTracking("Z1"));
            } else {
                assertThrows(IllegalStateException.class, () -> shipments.dispatch("S1", "TRK-1"));
                assertEquals("OCZEKUJE", shipments.orderTracking("Z1"));
            }
            assertEquals(List.of(MAIL), log.events());
        }
    }

    @Nested
    @DisplayName("zależności między modułami")
    class Structure {
        @Test
        @DisplayName("wysyłka nie zna odbiorców, a projekcja nie wraca do wysyłki po dane: brak cyklu")
        void noCycleAndShippingDoesNotKnowReceivers() {
            var dependencies = SourceDependencies.ofPackage(variantPackage());
            if (publishesEvents()) {
                assertEquals(Set.of(), dependencies.cycles());
                assertEquals(Set.of("events"), dependencies.dependencies().stream()
                        .filter(dependency -> dependency.startsWith("shipping ->"))
                        .map(dependency -> dependency.substring("shipping -> ".length()))
                        .collect(Collectors.toSet()));
            } else {
                assertEquals(Set.of("orders <-> shipping"), dependencies.cycles());
            }
        }
    }
}
