package pl.training.exercises.m9.ex02_order_aggregate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m9.ex02_order_aggregate.solution.Money;
import pl.training.exercises.m9.ex02_order_aggregate.solution.OrderLine;
import pl.training.exercises.m9.ex02_order_aggregate.solution.OrderRejected;
import pl.training.exercises.m9.ex02_order_aggregate.solution.OrderStatus;
import pl.training.exercises.m9.ex02_order_aggregate.solution.PurchaseOrder;
import pl.training.exercises.m9.ex02_order_aggregate.solution.Quantity;

/**
 * Uruchom tę klasę: grupa Start sprawdza Twój kod, grupa Solution - rozwiązanie wzorcowe.
 * Solution ma dodatkowe testy niezmienników: próbują złamać agregat z pominięciem serwisu.
 * W starcie takiej próby nie da się zablokować (publiczne settery), dlatego te testy dotyczą tylko rozwiązania.
 */
class PurchaseOrderTest {

    @Nested
    class Start extends PurchaseOrderContract {
        @Override
        protected OrderDesk desk() {
            return new pl.training.exercises.m9.ex02_order_aggregate.start.PurchaseOrderService();
        }
    }

    @Nested
    class Solution extends PurchaseOrderContract {
        @Override
        protected OrderDesk desk() {
            return new pl.training.exercises.m9.ex02_order_aggregate.solution.PurchaseOrderService();
        }

        private PurchaseOrder draft() {
            PurchaseOrder order = new PurchaseOrder("PO-1", "Biuro Kowalski");
            order.add("PAPIER-A4", Quantity.of(10), Money.of("21.90"));
            order.add("TONER", Quantity.of(1), Money.of("349.00"));
            return order;
        }

        @Test
        void aggregateHasNoSetters() {
            for (Class<?> type : List.of(PurchaseOrder.class, OrderLine.class, Money.class, Quantity.class)) {
                assertTrue(Arrays.stream(type.getMethods()).noneMatch(method -> method.getName().startsWith("set")),
                        type.getSimpleName() + " ma publiczny setter");
            }
        }

        @Test
        void linesCannotBeChangedFromOutside() {
            PurchaseOrder order = draft();

            assertThrows(UnsupportedOperationException.class, () -> order.lines().clear());
            assertThrows(UnsupportedOperationException.class,
                    () -> order.lines().add(new OrderLine("GRATIS", Quantity.of(1), Money.of("0.01"))));
            assertEquals(2, order.lines().size());
        }

        @Test
        void totalAlwaysEqualsSumOfLines() {
            PurchaseOrder order = draft();
            order.add("DLUGOPIS", Quantity.of(3), Money.of("0.99"));
            order.changeQuantity("PAPIER-A4", Quantity.of(4));
            order.remove("TONER");

            Money sum = order.lines().stream().map(OrderLine::value).reduce(Money.ZERO, Money::plus);
            assertEquals(Money.of("90.57"), order.total());
            assertEquals(sum, order.total());
        }

        @Test
        void sixthLineIsRejectedByTheRoot() {
            PurchaseOrder order = draft();
            order.add("P3", Quantity.of(1), Money.of("1.00"));
            order.add("P4", Quantity.of(1), Money.of("1.00"));
            order.add("P5", Quantity.of(1), Money.of("1.00"));

            OrderRejected rejected = assertThrows(OrderRejected.class,
                    () -> order.add("P6", Quantity.of(1), Money.of("1.00")));
            assertEquals("limit 5 pozycji", rejected.getMessage());
            assertEquals(5, order.lines().size());
        }

        @Test
        void confirmedOrderIsFrozen() {
            PurchaseOrder order = draft();
            order.confirm();

            assertThrows(OrderRejected.class, () -> order.add("KREDA", Quantity.of(1), Money.of("1.20")));
            assertThrows(OrderRejected.class, () -> order.changeQuantity("TONER", Quantity.of(2)));
            assertThrows(OrderRejected.class, () -> order.remove("TONER"));
            assertThrows(OrderRejected.class, order::confirm);
            assertEquals(OrderStatus.CONFIRMED, order.status());
            assertEquals(Money.of("568.00"), order.total());
        }

        @Test
        void rejectedOperationLeavesAggregateUnchanged() {
            PurchaseOrder order = draft();

            assertThrows(OrderRejected.class, () -> order.add("PAPIER-A4", Quantity.of(1), Money.of("19.90")));
            assertThrows(OrderRejected.class, () -> order.add("PAPIER-A4", Quantity.of(91), Money.of("21.90")));
            assertEquals(draft().lines(), order.lines());
        }

        @Test
        void invalidQuantityCannotBeCreated() {
            assertThrows(OrderRejected.class, () -> Quantity.of(0));
            assertThrows(OrderRejected.class, () -> Quantity.of(101));
            assertThrows(OrderRejected.class, () -> Quantity.of(60).plus(Quantity.of(41)));
            assertEquals(Quantity.of(100), Quantity.of(60).plus(Quantity.of(40)));
        }

        @Test
        void lineWithoutPositivePriceCannotBeCreated() {
            assertThrows(OrderRejected.class, () -> new OrderLine("KREDA", Quantity.of(1), Money.ZERO));
            assertThrows(OrderRejected.class, () -> new OrderLine("KREDA", Quantity.of(1), Money.of("-1.00")));
        }

        @Test
        void moneyIsComparedByValue() {
            assertEquals(Money.of("10.50"), Money.of("10.5"));
            assertEquals(Money.of("2.97"), Money.of("0.99").times(Quantity.of(3)));
            assertEquals(Map.of(Money.of("1.00"), "x"), Map.of(Money.of("1"), "x"));
        }
    }
}
