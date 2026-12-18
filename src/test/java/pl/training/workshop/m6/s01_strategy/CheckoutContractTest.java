package pl.training.workshop.m6.s01_strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Testy charakteryzujące kosztu dostawy, spisane przed refaktoryzacją (slajd 6, „Przebieg refaktoryzacji
 * do wzorca”, punkt 1): każdy wariant, granica progu, wartości nieznane i rodzaj zgłaszanego błędu.
 * Każdy wariant sceny (start, step1...) dziedziczy te same testy.
 */
abstract class CheckoutContractTest {

    /** Hook wariantu: jak utworzyć kasę w danym kroku. */
    protected abstract Checkout newCheckout();

    private static Order order(String total) {
        return new Order("Z1", new BigDecimal(total));
    }

    @Nested
    @DisplayName("znane metody dostawy")
    class KnownMethods {
        @Test
        @DisplayName("kurier kosztuje 14.99 niezależnie od wartości zamówienia")
        void courierChargesFlatFee() {
            assertEquals(new BigDecimal("14.99"), newCheckout().shippingCost(order("50.00"), "COURIER"));
            assertEquals(new BigDecimal("14.99"), newCheckout().shippingCost(order("5000.00"), "COURIER"));
        }

        @Test
        @DisplayName("paczkomat poniżej progu kosztuje 9.99")
        void parcelLockerChargesFeeBelowLimit() {
            assertEquals(new BigDecimal("9.99"), newCheckout().shippingCost(order("199.99"), "PARCEL_LOCKER"));
        }

        /** Łapie przepisanie warunku na {@code > 0} przy przenoszeniu gałęzi do {@code ParcelLockerShipping}. */
        @Test
        @DisplayName("paczkomat dokładnie na progu 200.00 jest darmowy (>=, nie >)")
        void parcelLockerIsFreeExactlyAtLimit() {
            assertEquals(BigDecimal.ZERO, newCheckout().shippingCost(order("200.00"), "PARCEL_LOCKER"));
        }

        @Test
        @DisplayName("odbiór osobisty jest darmowy")
        void pickupIsFree() {
            assertEquals(BigDecimal.ZERO, newCheckout().shippingCost(order("50.00"), "PICKUP"));
        }

        @Test
        @DisplayName("suma to wartość zamówienia plus koszt dostawy")
        void totalAddsShippingCost() {
            assertEquals(new BigDecimal("64.99"), newCheckout().total(order("50.00"), "COURIER"));
            assertEquals(new BigDecimal("250.00"), newCheckout().total(order("250.00"), "PARCEL_LOCKER"));
        }

        /**
         * Łapie wybór strategii raz na całe życie obiektu: zapamiętanie pierwszej strategii w polu kasy
         * albo przeniesienie wyboru do konstruktora (slajd „Dane strategii, moment wyboru…”).
         */
        @Test
        @DisplayName("jedna kasa liczy po kolei różne metody dostawy")
        void sameCheckoutServesDifferentMethods() {
            Checkout checkout = newCheckout();
            Order order = order("120.00");
            assertEquals(new BigDecimal("14.99"), checkout.shippingCost(order, "COURIER"));
            assertEquals(BigDecimal.ZERO, checkout.shippingCost(order, "PICKUP"));
            assertEquals(new BigDecimal("9.99"), checkout.shippingCost(order, "PARCEL_LOCKER"));
        }
    }

    @Nested
    @DisplayName("nieznane metody dostawy")
    class UnknownMethods {
        /**
         * Błąd pojawia się przy liczeniu kosztu, a nie przy tworzeniu kasy, i nie psuje kasy na kolejne
         * wywołania. Wybór przeniesiony do konstruktora zmieniłby moment błędu.
         */
        @Test
        @DisplayName("nieznana metoda: IllegalArgumentException z komunikatem przy liczeniu kosztu")
        void unknownMethodFailsWhenCostIsCalculated() {
            Checkout checkout = newCheckout();
            var error = assertThrows(IllegalArgumentException.class,
                    () -> checkout.shippingCost(order("50.00"), "DRONE"));
            assertEquals("unknown method: DRONE", error.getMessage());
            assertEquals(new BigDecimal("14.99"), checkout.shippingCost(order("50.00"), "COURIER"));
        }

        /** Łapie „ulepszenie” w postaci {@code equalsIgnoreCase}, {@code toUpperCase()} albo {@code Enum.valueOf}. */
        @Test
        @DisplayName("wielkość liter ma znaczenie: courier to nieznana metoda")
        void methodNameIsCaseSensitive() {
            var error = assertThrows(IllegalArgumentException.class,
                    () -> newCheckout().shippingCost(order("50.00"), "courier"));
            assertEquals("unknown method: courier", error.getMessage());
        }

        /**
         * Start woła {@code method.equals(...)}, więc brak metody to {@link NullPointerException}. Zapis
         * {@code "COURIER".equals(method)} zamieniłby go po cichu na {@code IllegalArgumentException}:
         * inny rodzaj błędu to zmiana zachowania (slajd 6, „Przebieg refaktoryzacji do wzorca”).
         */
        @Test
        @DisplayName("brak metody (null): NullPointerException, jak w start")
        void missingMethodFailsWithNullPointerException() {
            assertThrows(NullPointerException.class, () -> newCheckout().shippingCost(order("50.00"), null));
        }
    }
}
