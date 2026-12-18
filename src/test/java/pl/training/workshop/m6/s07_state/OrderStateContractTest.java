package pl.training.workshop.m6.s07_state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Tabela przejść ze slajdu 6.7 zapisana PRZED refaktoryzacją. Każdy wariant sceny (start, step1...)
 * dziedziczy te same testy i musi dać ten sam etap, te same skutki w bramce i ten sam komunikat błędu.
 *
 * <pre>
 * | Stan / operacja    | pay                  | ship    | cancel           |
 * | nowe               | obciążenie, opłacone | błąd    | anulowane        |
 * | opłacone           | błąd                 | wysłane | zwrot, anulowane |
 * | wysłane, anulowane | błąd                 | błąd    | błąd             |
 * </pre>
 */
abstract class OrderStateContractTest {
    private static final BigDecimal TOTAL = new BigDecimal("123.00");

    private final EventLog log = new EventLog();
    private boolean gatewayDown;

    private final Payments payments = new Payments() {
        @Override
        public void charge(String orderId, BigDecimal amount) {
            if (gatewayDown) {
                throw new IllegalStateException("gateway unavailable");
            }
            log.record("charge " + orderId + " " + amount);
        }

        @Override
        public void refund(String orderId) {
            log.record("refund " + orderId);
        }
    };

    /** Hook wariantu: jak utworzyć zamówienie w danym kroku. */
    protected abstract OrderOperations newOrder(String id, BigDecimal total, Payments payments);

    private OrderOperations order() {
        return newOrder("Z1", TOTAL, payments);
    }

    private OrderOperations paidOrder() {
        OrderOperations order = order();
        order.pay();
        return order;
    }

    private OrderOperations shippedOrder() {
        OrderOperations order = paidOrder();
        order.ship();
        return order;
    }

    private OrderOperations cancelledOrder() {
        OrderOperations order = order();
        order.cancel();
        return order;
    }

    private void assertRejected(Runnable operation, String message) {
        var error = assertThrows(IllegalStateException.class, operation::run);
        assertEquals(message, error.getMessage());
    }

    @Nested
    @DisplayName("nowe zamówienie")
    class NewOrder {
        @Test
        @DisplayName("pay obciąża bramkę kwotą zamówienia i przechodzi do PAID")
        void payChargesAndMovesToPaid() {
            OrderOperations order = order();
            order.pay();
            assertEquals(OrderStatus.PAID, order.status());
            assertEquals(List.of("charge Z1 123.00"), log.events());
        }

        @Test
        @DisplayName("ship jest niedozwolone")
        void shipIsRejected() {
            OrderOperations order = order();
            assertRejected(order::ship, "cannot ship order in state NEW");
            assertEquals(OrderStatus.NEW, order.status());
        }

        @Test
        @DisplayName("cancel anuluje bez zwrotu")
        void cancelWithoutRefund() {
            OrderOperations order = order();
            order.cancel();
            assertEquals(OrderStatus.CANCELLED, order.status());
            assertEquals(List.of(), log.events());
        }

        @Test
        @DisplayName("awaria bramki przy pay zostawia zamówienie NEW - najpierw obciążenie, potem zmiana stanu")
        void gatewayFailureKeepsOrderNew() {
            gatewayDown = true;
            OrderOperations order = order();
            assertThrows(IllegalStateException.class, order::pay);
            assertEquals(OrderStatus.NEW, order.status());
            assertEquals(List.of(), log.events());
        }
    }

    @Nested
    @DisplayName("opłacone zamówienie")
    class PaidOrder {
        @Test
        @DisplayName("ponowne pay jest niedozwolone i nie obciąża drugi raz")
        void secondPayIsRejected() {
            OrderOperations order = paidOrder();
            assertRejected(order::pay, "cannot pay order in state PAID");
            assertEquals(List.of("charge Z1 123.00"), log.events());
        }

        @Test
        @DisplayName("ship przechodzi do SHIPPED")
        void shipMovesToShipped() {
            OrderOperations order = paidOrder();
            order.ship();
            assertEquals(OrderStatus.SHIPPED, order.status());
        }

        @Test
        @DisplayName("cancel zwraca pieniądze dokładnie raz i anuluje")
        void cancelRefundsOnce() {
            OrderOperations order = paidOrder();
            order.cancel();
            assertEquals(OrderStatus.CANCELLED, order.status());
            assertEquals(List.of("charge Z1 123.00", "refund Z1"), log.events());
        }
    }

    @Nested
    @DisplayName("wysłane zamówienie")
    class ShippedOrder {
        @Test
        @DisplayName("pay jest niedozwolone")
        void payIsRejected() {
            assertRejected(shippedOrder()::pay, "cannot pay order in state SHIPPED");
        }

        @Test
        @DisplayName("ship jest niedozwolone")
        void shipIsRejected() {
            assertRejected(shippedOrder()::ship, "cannot ship order in state SHIPPED");
        }

        @Test
        @DisplayName("cancel jest niedozwolone i nie zwraca pieniędzy")
        void cancelIsRejected() {
            OrderOperations order = shippedOrder();
            assertRejected(order::cancel, "cannot cancel order in state SHIPPED");
            assertEquals(OrderStatus.SHIPPED, order.status());
            assertEquals(0, log.count("refund"));
        }
    }

    @Nested
    @DisplayName("anulowane zamówienie")
    class CancelledOrder {
        @Test
        @DisplayName("pay jest niedozwolone i nie obciąża")
        void payIsRejected() {
            OrderOperations order = cancelledOrder();
            assertRejected(order::pay, "cannot pay order in state CANCELLED");
            assertEquals(List.of(), log.events());
        }

        @Test
        @DisplayName("ship jest niedozwolone")
        void shipIsRejected() {
            assertRejected(cancelledOrder()::ship, "cannot ship order in state CANCELLED");
        }

        @Test
        @DisplayName("ponowne cancel jest niedozwolone")
        void cancelIsRejected() {
            assertRejected(cancelledOrder()::cancel, "cannot cancel order in state CANCELLED");
        }
    }
}
