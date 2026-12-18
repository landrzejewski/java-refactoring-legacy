package pl.training.workshop.m3.s01b_kiss;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import pl.training.support.Sources;

/** Kontrakt sceny m3/s01b. Ten sam zestaw testów przechodzi dla start i każdego kroku. */
abstract class PaymentFeesContractTest {

    protected abstract PaymentFees fees();

    protected abstract String variantPackage();

    /** Hook: czy wariant ma jeszcze parametr-flagę {@code boolean isReturn} (start i step1: tak, od step2: nie). */
    protected abstract boolean hasFlagArgument();

    @Nested
    @DisplayName("opłaty")
    class FeesTests {
        @ParameterizedTest(name = "kwota {0}: karta {1}, zwrot {2}")
        @CsvSource({
                "10.00, 0.50, 0.50",
                "100.00, 1.50, 1.50",
                "666.00, 9.99, 9.99"})
        @DisplayName("dziś obie opłaty liczy się tym samym wzorem")
        void bothFeesLookTheSameToday(String amount, String card, String ret) {
            assertEquals(new BigDecimal(card), fees().cardFee(new BigDecimal(amount)));
            assertEquals(new BigDecimal(ret), fees().returnFee(new BigDecimal(amount)));
        }

        /**
         * Pułapka (DRY źle zrozumiane): kod {@code CardFee} i {@code ReturnFee} wygląda podobnie, więc kusi
         * połączyć je z powrotem. Limit 9.99 zł należy do regulaminu zwrotów, nie do umowy z operatorem.
         * Ten test łapie limit przeniesiony do opłaty kartowej.
         */
        @Test
        @DisplayName("limit 9.99 zł dotyczy tylko zwrotu, nie płatności kartą")
        void capAppliesOnlyToReturns() {
            assertEquals(new BigDecimal("10.00"), fees().cardFee(new BigDecimal("666.67")));
            assertEquals(new BigDecimal("15.00"), fees().cardFee(new BigDecimal("1000.00")));
            assertEquals(new BigDecimal("9.99"), fees().returnFee(new BigDecimal("666.67")));
            assertEquals(new BigDecimal("9.99"), fees().returnFee(new BigDecimal("1000.00")));
        }

        @Test
        @DisplayName("minimum 0.50 zł i zaokrąglenie HALF_UP")
        void minimumAndRounding() {
            assertEquals(new BigDecimal("0.50"), fees().cardFee(new BigDecimal("33.33")));
            assertEquals(new BigDecimal("0.51"), fees().cardFee(new BigDecimal("34.00")));
            assertEquals(new BigDecimal("0.52"), fees().returnFee(new BigDecimal("34.67")));
        }
    }

    @Nested
    @DisplayName("numer zwrotu")
    class ReturnNumberTests {
        @ParameterizedTest(name = "„{0}” jest poprawny")
        @ValueSource(strings = {"ZW-2026-000123", "ZW-2000-000001", "ZW-2099-999999"})
        @DisplayName("poprawne numery")
        void valid(String number) {
            assertTrue(fees().isValidReturnNumber(number));
        }

        /**
         * Pierwsza reguła Becka: uproszczenie, które gubi przypadek brzegowy, jest błędem. Ruch
         * „{@code startsWith("ZW-") && length() == 14}” przepuści same zera i rok 1999; ruch
         * {@code Character.isDigit} przepuści cyfry arabskie (wiersz z ٠٠٠١٢٣).
         */
        @ParameterizedTest(name = "„{0}” jest odrzucony")
        @ValueSource(strings = {"ZW-2026-000000", "ZW-1999-000123", "ZW-2100-000123", "zw-2026-000123",
                "ZW-2026-00123", "ZW-2026-0001234", "ZW2026-000123", " ZW-2026-000123", "ZW-2026-000123-",
                "ZW-2026-٠٠٠١٢٣", "ZW-20a6-000123", ""})
        @DisplayName("niepoprawne numery")
        void invalid(String number) {
            assertFalse(fees().isValidReturnNumber(number));
        }

        @Test
        @DisplayName("null to numer niepoprawny, a nie NullPointerException")
        void nullIsInvalid() {
            assertFalse(fees().isValidReturnNumber(null));
        }
    }

    @Test
    @DisplayName("miara: parametr-flaga boolean isReturn")
    void flagArgument() {
        boolean found = Sources.javaFiles(variantPackage()).stream().map(Sources::read)
                .anyMatch(text -> text.contains("boolean isReturn"));
        assertEquals(hasFlagArgument(), found);
    }
}
