package pl.training.exercises.m1.ex02_picking_fee;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Kontrakt ćwiczenia. Testy opłaty są pominięte, dopóki hook {@code fee()} zwraca {@code null} - czyli dopóki
 * reguły nie da się wywołać bez terminala w hali. Wartości oczekiwane opisują to, co kod ROBI.
 */
abstract class PickingFeeContractTest {

    protected abstract Dispatching job();

    /** Hook: opłata wywoływana bezpośrednio; {@code null}, gdy wariant nie ma takiego miejsca. */
    protected PickingFee fee() {
        return null;
    }

    private String fee(int lines, boolean fragile) {
        return fee().fee(lines, fragile).toPlainString();
    }

    @Test
    @DisplayName("run() nie da się uruchomić w teście - wymaga terminala magazynu")
    void runNeedsWarehouseTerminal() {
        var error = assertThrows(IllegalStateException.class, () -> job().run("PARTIA-7"));
        assertTrue(error.getMessage().startsWith("WarehouseScanner"));
    }

    @Nested
    @DisplayName("opłata za kompletację (pomijana, gdy reguła jest dostępna tylko przez run())")
    class Fee {
        @BeforeEach
        void requireReachableRule() {
            assumeTrue(fee() != null, "wyodrębnij regułę opłaty i podaj ją w hooku fee()");
        }

        @Test
        @DisplayName("jedna linia: opłata podstawowa 2.50")
        void baseFee() {
            assertEquals("2.50", fee(1, false));
        }

        /**
         * Łapie „poprawkę” zgodną z instrukcją WMS: dopłatę liczoną już za 5. linię ({@code lines - 4}),
         * czyli 2.90 dla 5 linii. Sama zamiana {@code >} na {@code >=} przy {@code lines - 5} jest równoważna.
         */
        @Test
        @DisplayName("RYZYKO: dopłata od 6. linii, choć instrukcja WMS mówi «od 5. linii» - utrwalone")
        void surchargeStartsAtSixthLine_manualSaysFifth() {
            assertEquals("2.50", fee(5, false));
            assertEquals("2.90", fee(6, false));
        }

        @Test
        @DisplayName("opłata za linie ma limit 15.00")
        void lineFeeIsCapped() {
            assertEquals("15.00", fee(40, false));
        }

        /** Łapie przeniesienie limitu na sam koniec: min(15 + 3, 15) = 15.00 zamiast 18.00. */
        @Test
        @DisplayName("dopłata za kruche dochodzi PO limicie - 18.00, nie 15.00")
        void fragileSurchargeAfterCap() {
            assertEquals("18.00", fee(40, true));
        }

        @Test
        @DisplayName("kruche przy małym zamówieniu: 2.50 + 3.00")
        void fragileSmallOrder() {
            assertEquals("5.50", fee(1, true));
        }
    }
}
