package pl.training.exercises.m6.ex13_return_lines;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Zachowanie kasy zwrotów, wspólne dla start (Twój kod) i solution.
 * Regulamin: opłata manipulacyjna 9,99 zł RAZ za operację zwrotu; brak przelewu, gdy zwrot nie przekracza opłaty.
 */
abstract class ReturnDeskContractTest {
    private static final ReturnLine BOOKS = new ReturnLine("BOOK-1", 2, new BigDecimal("89.00"));
    private static final ReturnLine MUG = new ReturnLine("MUG-1", 1, new BigDecimal("24.50"));
    private static final ReturnLine STICKER = new ReturnLine("STICKER-1", 1, new BigDecimal("4.99"));

    private final EventLog log = new EventLog();
    private final Warehouse warehouse = (sku, quantity) -> log.record("restock " + sku + " x" + quantity);
    private final RefundGateway gateway = (orderId, amount) -> log.record("refund " + orderId + " " + amount);

    protected abstract ReturnDesk newDesk(Warehouse warehouse, RefundGateway gateway);

    private ReturnDesk desk() {
        return newDesk(warehouse, gateway);
    }

    @Nested
    @DisplayName("zwrot jednej pozycji")
    class One {
        @Test
        @DisplayName("przyjmuje towar, potem przelewa wartość minus opłata")
        void restocksThenRefundsValueMinusFee() {
            assertEquals(new BigDecimal("168.01"), desk().returnOne("ZAM-7", BOOKS));
            assertEquals(List.of("restock BOOK-1 x2", "refund ZAM-7 168.01"), log.events());
        }

        @Test
        @DisplayName("zwrot nieprzekraczający opłaty: towar przyjęty, przelewu brak, wynik 0.00")
        void cheapItemIsRestockedWithoutRefund() {
            assertEquals(new BigDecimal("0.00"), desk().returnOne("ZAM-7", STICKER));
            assertEquals(List.of("restock STICKER-1 x1"), log.events());
        }
    }

    @Nested
    @DisplayName("zwrot kilku pozycji w jednej operacji")
    class Many {
        /**
         * Łapie główną pułapkę: kompozyt, który dla każdej pozycji woła zwrot jednej pozycji,
         * pobiera opłatę dwa razy (wynik 182.52 zamiast 192.51) i zleca dwa przelewy.
         */
        @Test
        @DisplayName("opłata pobrana raz za całą operację i jeden przelew")
        void oneFeeAndOneRefundForWholeReturn() {
            assertEquals(new BigDecimal("192.51"), desk().returnAll("ZAM-7", List.of(BOOKS, MUG)));
            assertEquals(1, log.count("refund"));
            assertEquals(List.of("refund ZAM-7 192.51"), log.eventsStartingWith("refund"));
        }

        /** Łapie: przelew zlecany przed przyjęciem towaru albo przeplatanie przyjęć z przelewami. */
        @Test
        @DisplayName("najpierw wszystkie przyjęcia w kolejności pozycji, na końcu przelew")
        void restocksInLineOrderThenRefunds() {
            desk().returnAll("ZAM-7", List.of(MUG, BOOKS));
            assertEquals(List.of("restock MUG-1 x1", "restock BOOK-1 x2", "refund ZAM-7 192.51"), log.events());
        }

        /** Łapie: opłatę liczoną od każdej pozycji osobno - tania pozycja w grupie nie jest „za tania”. */
        @Test
        @DisplayName("tania pozycja w grupie liczy się do wartości całego zwrotu")
        void cheapItemCountsTowardsGroupValue() {
            assertEquals(new BigDecimal("19.50"), desk().returnAll("ZAM-7", List.of(MUG, STICKER)));
        }

        /** Łapie: pustą grupę obsłużoną przez kompozyt - dałby 0.00 zamiast wyjątku. */
        @Test
        @DisplayName("pusta lista pozycji to błąd, jak w starej metodzie listowej")
        void emptyReturnIsRejected() {
            var error = assertThrows(IllegalArgumentException.class, () -> desk().returnAll("ZAM-7", List.of()));
            assertEquals("nothing to return for ZAM-7", error.getMessage());
            assertEquals(List.of(), log.events());
        }

        @Test
        @DisplayName("jedna pozycja przez przycisk „kilka” daje to samo co przez „jedna”")
        void singletonListEqualsSingleReturn() {
            assertEquals(new BigDecimal("168.01"), desk().returnAll("ZAM-7", List.of(BOOKS)));
            assertEquals(List.of("restock BOOK-1 x2", "refund ZAM-7 168.01"), log.events());
        }
    }
}
