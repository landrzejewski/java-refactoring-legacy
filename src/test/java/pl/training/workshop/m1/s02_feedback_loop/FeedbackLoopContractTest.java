package pl.training.workshop.m1.s02_feedback_loop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Pętla informacji zwrotnej (slajd 1.2). Testy reguły rabatu są POMIJANE w start i step1, bo reguły nie da się
 * wywołać bez bazy produkcyjnej - raport testów pokazuje to wprost (skipped). Od step2 te same testy działają
 * w milisekundach.
 */
abstract class FeedbackLoopContractTest {

    /** Hook wariantu: przeliczenie całego zamówienia. */
    protected abstract OrderProcessing processor();

    /** Hook wariantu: reguła rabatu wywoływana bezpośrednio; {@code null}, gdy wariant nie ma takiego miejsca. */
    protected QuantityPricing pricing() {
        return null;
    }

    private String lineTotal(int qty, String unitPrice) {
        return pricing().lineTotal(qty, new BigDecimal(unitPrice)).toPlainString();
    }

    /** „Edytuj i módl się”: w każdym wariancie process() wymaga bazy produkcyjnej. */
    @Test
    @DisplayName("process() nie da się uruchomić w teście - wymaga bazy produkcyjnej")
    void processNeedsProductionDatabase() {
        var error = assertThrows(IllegalStateException.class, () -> processor().process("ZAM-1"));
        assertTrue(error.getMessage().startsWith("ProductionDb"));
    }

    @Nested
    @DisplayName("reguła rabatu ilościowego (pomijana, gdy nie da się jej wywołać bez bazy)")
    class BulkDiscountRule {
        @BeforeEach
        void requireReachableRule() {
            assumeTrue(pricing() != null, "w tym wariancie reguła jest dostępna tylko przez process()");
        }

        @Test
        @DisplayName("10 sztuk: bez rabatu")
        void noDiscountForTenPieces() {
            assertEquals("99.90", lineTotal(10, "9.99"));
        }

        /**
         * Ryzyko funkcjonalne ze slajdu 1.2: reguła znana tylko z kodu. Test utrwala zachowanie (od 11 sztuk),
         * a nie regulamin (od 10). Łapie „oczywistą poprawkę” {@code qty >= 10} przy nazywaniu stałej.
         */
        @Test
        @DisplayName("RYZYKO: rabat od 11 sztuk, choć regulamin mówi o 10 - utrwalone, nie naprawione")
        void discountStartsAt11_regulationSays10() {
            assertEquals("99.90", lineTotal(10, "9.99"));
            assertEquals("104.40", lineTotal(11, "9.99"));
        }

        /** Łapie przeniesienie rabatu na cenę jednostkową: 9.99 x 0.95 = 9.49, 9.49 x 11 = 104.39. */
        @Test
        @DisplayName("zaokrąglana jest cała linia, nie cena jednostkowa")
        void roundsLineNotUnitPrice() {
            assertEquals("104.40", lineTotal(11, "9.99"));
        }

        /** Łapie zapis „wartość minus zaokrąglony rabat”: 12.10 - 0.61 = 11.49 zamiast 11.50. */
        @Test
        @DisplayName("zaokrąglana jest wartość po rabacie, nie sama kwota rabatu")
        void roundsDiscountedTotalNotDiscount() {
            assertEquals("11.50", lineTotal(11, "1.10"));
        }
    }
}
