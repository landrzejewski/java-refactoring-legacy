package pl.training.exercises.m7.ex04_free_shipping_rule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

/**
 * Reguła „darmowa dostawa powyżej 200 zł” opisana osobno w każdym z trzech miejsc (krok 1 ze slajdu 7.4),
 * z granicą 200,00 / 200,01. Do tego dwa terminy po 14 dni, które NIE są tą samą wiedzą.
 * Wspólny dla start i solution.
 */
abstract class FreeShippingContractTest {
    private static final LocalDate MARCH_14 = LocalDate.of(2026, 3, 14);

    protected abstract CartView cart();

    protected abstract CheckoutView checkout();

    protected abstract InvoiceView invoice();

    /** Pakiet wariantu, którego źródła czyta test struktury, np. {@code ...ex04_free_shipping_rule.start}. */
    protected abstract String variantPackage();

    private static BigDecimal amount(String value) {
        return new BigDecimal(value);
    }

    @Nested
    @DisplayName("podgląd koszyka")
    class Cart {
        @Test
        @DisplayName("dokładnie 200,00 zł - dostawa płatna (próg wyłączny)")
        void exactlyThresholdIsCharged() {
            assertEquals(amount("14.99"), cart().shippingCost(amount("200.00")));
        }

        @Test
        @DisplayName("200,01 zł - dostawa gratis")
        void aboveThresholdIsFree() {
            assertEquals(amount("0.00"), cart().shippingCost(amount("200.01")));
        }

        @Test
        @DisplayName("50,00 zł - dostawa płatna")
        void smallCartIsCharged() {
            assertEquals(amount("14.99"), cart().shippingCost(amount("50.00")));
        }
    }

    @Nested
    @DisplayName("podsumowanie przed płatnością")
    class Checkout {
        @Test
        @DisplayName("dokładnie 200,00 zł - do zapłaty 214,99")
        void exactlyThresholdAddsShipping() {
            assertEquals(amount("214.99"), checkout().amountDue(amount("200.00")));
        }

        @Test
        @DisplayName("200,01 zł - do zapłaty 200,01")
        void aboveThresholdNoShipping() {
            assertEquals(amount("200.01"), checkout().amountDue(amount("200.01")));
        }
    }

    @Nested
    @DisplayName("projekt faktury")
    class Invoice {
        @Test
        @DisplayName("dokładnie 200,00 zł - pozycja dostawy 14,99")
        void exactlyThresholdChargedLine() {
            assertEquals(List.of("Towar: 200.00", "Dostawa: 14.99"), invoice().lines(amount("200.00")));
        }

        @Test
        @DisplayName("200,01 zł - dostawa gratis")
        void aboveThresholdFreeLine() {
            assertEquals(List.of("Towar: 200.01", "Dostawa: 0.00 (gratis)"), invoice().lines(amount("200.01")));
        }
    }

    @Nested
    @DisplayName("terminy po 14 dni - różna wiedza")
    class Deadlines {
        @Test
        @DisplayName("odstąpienie od umowy: 14 dni od doręczenia")
        void returnWindow() {
            assertEquals(LocalDate.of(2026, 3, 28), cart().returnDeadline(MARCH_14));
        }

        @Test
        @DisplayName("termin płatności faktury: 14 dni od wystawienia")
        void paymentTerm() {
            assertEquals(LocalDate.of(2026, 3, 28), invoice().paymentDue(MARCH_14));
        }

        /**
         * Łapie naiwne „usunięcie powtórzenia”: wspólną stałą {@code FOURTEEN_DAYS} albo {@code DEFAULT_TERM}
         * dla dwóch przepisów. Dziś mają tę samą wartość, ale zmieniają się z różnych powodów.
         */
        @Test
        @DisplayName("okno zwrotu i termin płatności to dwie osobne stałe w dwóch klasach")
        void deadlinesAreSeparateKnowledge() {
            Path returns = declaring("RETURN_WINDOW_DAYS = 14");
            Path payments = declaring("PAYMENT_TERM_DAYS = 14");
            assertNotEquals(returns, payments);
        }

        private Path declaring(String declaration) {
            List<Path> files = Sources.javaFiles(variantPackage()).stream()
                    .filter(file -> Sources.read(file).contains("static final int " + declaration))
                    .toList();
            assertEquals(1, files.size(), () -> "stała " + declaration + " powinna być zadeklarowana dokładnie raz");
            return files.getFirst();
        }
    }
}
