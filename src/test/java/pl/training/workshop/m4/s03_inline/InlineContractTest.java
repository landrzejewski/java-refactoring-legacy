package pl.training.workshop.m4.s03_inline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Zachowanie zapisane przed wklejaniem zmiennych i metod (slajdy 4.3). Wspólne dla start i każdego kroku. */
abstract class InlineContractTest {
    private static final LocalDateTime PROMISED = LocalDateTime.of(2026, 5, 4, 12, 0);

    protected abstract CartOperations newCartService();

    protected abstract SettlementQuery newOrderQueries();

    protected abstract RatingPolicy newStandardRating();

    protected abstract RatingPolicy newExpressRating();

    private static Courier courierWithLateDeliveries(int late) {
        List<Delivery> deliveries = new ArrayList<>();
        for (int i = 0; i < late; i++) {
            deliveries.add(new Delivery(PROMISED, PROMISED.plusHours(3)));
        }
        deliveries.add(new Delivery(PROMISED, PROMISED.minusHours(1)));
        deliveries.add(new Delivery(PROMISED, PROMISED));
        return new Courier("Kurier " + late, deliveries);
    }

    @Nested
    @DisplayName("usuwanie linii z koszyka")
    class RemovingLines {
        /**
         * Łapie wklejenie {@code productId} bez zachowania typu: {@code remove(line.productId())} wybiera
         * {@code remove(int index)} i usuwa element o indeksie 2 (produkt 7), a nie produkt 2.
         */
        @Test
        @DisplayName("usunięcie produktu 2 z [5, 2, 7] daje [5, 7] - usuwamy wartość, nie indeks")
        void removesProductByIdNotByIndex() {
            Cart cart = new Cart(List.of(5, 2, 7));
            newCartService().removeLine(cart, new CartLine(2, 1));
            assertEquals(List.of(5, 7), cart.productIds());
        }

        @Test
        @DisplayName("produkt dodany dwa razy: usuwane jest tylko pierwsze wystąpienie")
        void removesFirstOccurrenceOnly() {
            Cart cart = new Cart(List.of(2, 5, 2));
            newCartService().removeLine(cart, new CartLine(2, 1));
            assertEquals(List.of(5, 2), cart.productIds());
        }

        /** Przy {@code remove(int)} produkt 1 zostałby potraktowany jak indeks i usunąłby produkt 7. */
        @Test
        @DisplayName("produktu nie ma w koszyku: koszyk bez zmian")
        void missingProductLeavesCartUntouched() {
            Cart cart = new Cart(List.of(5, 7));
            newCartService().removeLine(cart, new CartLine(1, 1));
            assertEquals(List.of(5, 7), cart.productIds());
        }
    }

    @Nested
    @DisplayName("rozliczenie zamówienia")
    class Settlement {
        @Test
        @DisplayName("wpłacona pełna kwota: zamówienie rozliczone")
        void fullyPaidOrderIsSettled() {
            PlacedOrder order = new PlacedOrder("ZAM-1", new BigDecimal("199.90"), new BigDecimal("199.90"));
            assertTrue(newOrderQueries().isSettled(order));
        }

        @Test
        @DisplayName("niedopłata: zamówienie nierozliczone")
        void underpaidOrderIsNotSettled() {
            PlacedOrder order = new PlacedOrder("ZAM-2", new BigDecimal("199.90"), new BigDecimal("150.00"));
            assertFalse(newOrderQueries().isSettled(order));
        }
    }

    @Nested
    @DisplayName("ocena kuriera")
    class Rating {
        @Test
        @DisplayName("kurier standardowy: 3 spóźnienia to jeszcze ocena 1")
        void standardCourierToleratesThreeLateDeliveries() {
            assertEquals(1, newStandardRating().rating(courierWithLateDeliveries(3)));
        }

        @Test
        @DisplayName("kurier standardowy: 6 spóźnień to ocena 2")
        void standardCourierWithSixLateDeliveries() {
            assertEquals(2, newStandardRating().rating(courierWithLateDeliveries(6)));
        }

        /**
         * Łapie wklejenie {@code tooManyLateDeliveries} do {@code rating} w klasie bazowej: metoda jest nadpisana,
         * więc po wklejeniu obiekt {@code ExpressCourierRating} wykonuje próg bazowy (wiązanie dynamiczne znika).
         * Test woła ocenę przez typ interfejsu, jak każdy klient.
         */
        @Test
        @DisplayName("kurier ekspresowy: 3 spóźnienia to już ocena 2 (nadpisany próg działa)")
        void expressCourierUsesOverriddenThreshold() {
            RatingPolicy rating = newExpressRating();
            assertEquals(2, rating.rating(courierWithLateDeliveries(3)));
        }

        @Test
        @DisplayName("kurier ekspresowy: 2 spóźnienia to ocena 1")
        void expressCourierToleratesTwoLateDeliveries() {
            assertEquals(1, newExpressRating().rating(courierWithLateDeliveries(2)));
        }

        @Test
        @DisplayName("doręczenie dokładnie o obiecanej godzinie nie jest spóźnione")
        void onTimeDeliveryIsNotLate() {
            List<Delivery> onTime = new ArrayList<>();
            for (int i = 0; i < 3; i++) {
                onTime.add(new Delivery(PROMISED, PROMISED));
            }
            assertEquals(1, newExpressRating().rating(new Courier("Punktualny", onTime)));
        }
    }
}
