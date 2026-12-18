package pl.training.exercises.m4.ex05_delivery_sla;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Terminy doręczeń, wspólne dla start (Twój kod) i solution. Przewoźnik INPOST ma 2 dni, DPD 3 dni. */
abstract class DeliveriesContractTest {
    private static final LocalDate MONDAY = LocalDate.of(2026, 4, 6);

    private Deliveries deliveries;

    protected abstract Deliveries newDeliveries();

    @BeforeEach
    void setUp() {
        deliveries = newDeliveries();
        deliveries.addCarrier("INPOST", 2);
        deliveries.addCarrier("DPD", 3);
        deliveries.dispatch("PRZ-1", "INPOST", MONDAY);
        deliveries.dispatch("PRZ-2", "DPD", MONDAY);
    }

    @Test
    @DisplayName("ostatni dzień terminu to jeszcze nie spóźnienie, dzień później już tak")
    void lastDayIsStillOnTime() {
        assertFalse(deliveries.isLate("PRZ-1", MONDAY.plusDays(2)));
        assertTrue(deliveries.isLate("PRZ-1", MONDAY.plusDays(3)));
    }

    @Test
    @DisplayName("doręczona w terminie nie jest spóźniona także później")
    void deliveredOnTimeStaysOnTime() {
        deliveries.deliver("PRZ-1", MONDAY.plusDays(1));
        assertFalse(deliveries.isLate("PRZ-1", MONDAY.plusDays(10)));
    }

    /** Łapie {@code shipments.get(id).isLate(today)} bez sprawdzenia null po przeniesieniu metody. */
    @Test
    @DisplayName("nieznana przesyłka: nie jest spóźniona i nie ma NPE")
    void unknownShipmentIsNotLate() {
        assertFalse(assertDoesNotThrow(() -> deliveries.isLate("PRZ-404", MONDAY.plusDays(9))));
    }

    @Test
    @DisplayName("lista spóźnionych: kolejność listy, nieznane pominięte bez NPE")
    void lateShipmentsSkipUnknown() {
        List<String> late = assertDoesNotThrow(
                () -> deliveries.lateShipments(Arrays.asList("PRZ-2", "PRZ-404", "PRZ-1"), MONDAY.plusDays(4)));
        assertEquals(List.of("PRZ-2 (DPD)", "PRZ-1 (INPOST)"), late);
    }

    /** Łapie przeniesienie pola przez referencję do przewoźnika: nowy cennik przesunąłby termin przesyłki w drodze. */
    @Test
    @DisplayName("nowy cennik przewoźnika nie zmienia terminu przesyłki już nadanej")
    void slaChangeDoesNotAffectShipmentsInTransit() {
        deliveries.changeSla("INPOST", 5);
        assertTrue(deliveries.isLate("PRZ-1", MONDAY.plusDays(3)));
    }

    @Test
    @DisplayName("przesyłka nadana po zmianie cennika ma nowy termin")
    void newShipmentUsesNewSla() {
        deliveries.changeSla("INPOST", 5);
        deliveries.dispatch("PRZ-3", "INPOST", MONDAY);
        assertFalse(deliveries.isLate("PRZ-3", MONDAY.plusDays(5)));
    }
}
