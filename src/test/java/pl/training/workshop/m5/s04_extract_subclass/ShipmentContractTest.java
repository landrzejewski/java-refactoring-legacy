package pl.training.workshop.m5.s04_extract_subclass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Przesyłka zwykła i z wniesieniem. Wspólne dla start i wszystkich kroków. Przesyłki powstają przez formularz
 * {@link ShippingDeskOperations} (konstruktor {@code Shipment} znika w kroku 1) i są wołane przez typ kontraktu.
 */
abstract class ShipmentContractTest {
    private static final String ADDRESS = "Kraków, Długa 1";
    private static final BigDecimal LIGHT = new BigDecimal("12.5");
    private static final BigDecimal HEAVY = new BigDecimal("31");

    private final EventLog log = new EventLog();
    private final Courier courier = new Courier() {
        @Override
        public void bookAppointment(String address) {
            log.record("appointment " + address);
        }

        @Override
        public void pickUp(String label, int couriers) {
            log.record("pickup " + label + " x" + couriers);
        }
    };

    /** Hook wariantu: {@code new ShippingDesk()}. */
    protected abstract ShippingDeskOperations newDesk();

    /** Hook wariantu: {@code new CourierDispatcher(courier).dispatch((Shipment) shipment)}. */
    protected abstract void dispatch(ShipmentInfo shipment, Courier courier);

    private ShipmentInfo standard(BigDecimal weightKg) {
        return newDesk().create(ADDRESS, weightKg, false, null);
    }

    private ShipmentInfo carryIn(BigDecimal weightKg, int floor) {
        return newDesk().create(ADDRESS, weightKg, true, floor);
    }

    @Nested
    @DisplayName("koszt")
    class Cost {
        @Test
        @DisplayName("zwykła przesyłka: stawka podstawowa, ciężka z dopłatą")
        void standardCost() {
            assertEquals(new BigDecimal("15.00"), standard(LIGHT).cost());
            assertEquals(new BigDecimal("25.00"), standard(HEAVY).cost());
        }

        @Test
        @DisplayName("wniesienie na parter (piętro 0) nie kosztuje więcej")
        void carryInGroundFloor() {
            assertEquals(new BigDecimal("15.00"), carryIn(LIGHT, 0).cost());
        }

        @Test
        @DisplayName("wniesienie: 5 zł za każde piętro (3 -> 30.00, 4 -> 35.00)")
        void carryInFeePerFloor() {
            assertEquals(new BigDecimal("30.00"), carryIn(LIGHT, 3).cost());
            assertEquals(new BigDecimal("35.00"), carryIn(LIGHT, 4).cost());
        }
    }

    @Nested
    @DisplayName("etykieta")
    class Label {
        @Test
        void standardLabel() {
            assertEquals("Kurier: Kraków, Długa 1", standard(LIGHT).label());
        }

        @Test
        void carryInLabelShowsFloor() {
            assertEquals("Kurier: Kraków, Długa 1 (wniesienie, piętro 4)", carryIn(LIGHT, 4).label());
        }
    }

    /** Granice reguły {@code floor > 3 && weight > 30}: łapie zamianę {@code >} na {@code >=}. */
    @Nested
    @DisplayName("dwóch kurierów")
    class TwoCouriers {
        @Test
        @DisplayName("piętro 4 i 31 kg: dwóch kurierów")
        void fourthFloorHeavyNeedsTwo() {
            assertTrue(carryIn(HEAVY, 4).requiresTwoCouriers());
        }

        @Test
        @DisplayName("piętro 3 i 31 kg: jeden kurier")
        void thirdFloorHeavyNeedsOne() {
            assertFalse(carryIn(HEAVY, 3).requiresTwoCouriers());
        }

        @Test
        @DisplayName("piętro 4 i dokładnie 30 kg: jeden kurier")
        void fourthFloorThirtyKiloNeedsOne() {
            assertFalse(carryIn(new BigDecimal("30"), 4).requiresTwoCouriers());
        }

        /**
         * Zwykła przesyłka ma {@code floor == null}. Łapie przestawienie warunku ({@code floor > 3 && carryIn})
         * albo przeniesienie reguły w dół bez nadpisania w klasie bazowej - oba dają NPE.
         */
        @Test
        @DisplayName("ciężka zwykła przesyłka: jeden kurier i żadnego NullPointerException")
        void heavyStandardNeverNeedsTwo() {
            assertFalse(standard(HEAVY).requiresTwoCouriers());
        }
    }

    @Nested
    @DisplayName("zlecenie kurierowi")
    class Dispatch {
        @Test
        @DisplayName("wniesienie: najpierw umówienie terminu, potem odbiór")
        void carryInBooksAppointmentFirst() {
            dispatch(carryIn(HEAVY, 5), courier);
            assertEquals(List.of(
                    "appointment Kraków, Długa 1",
                    "pickup Kurier: Kraków, Długa 1 (wniesienie, piętro 5) x2"), log.events());
        }

        @Test
        @DisplayName("zwykła przesyłka: tylko odbiór, bez umawiania terminu")
        void standardSkipsAppointment() {
            dispatch(standard(HEAVY), courier);
            assertEquals(List.of("pickup Kurier: Kraków, Długa 1 x1"), log.events());
        }
    }
}
