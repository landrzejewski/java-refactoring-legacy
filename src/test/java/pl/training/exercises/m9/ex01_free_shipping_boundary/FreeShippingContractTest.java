package pl.training.exercises.m9.ex01_free_shipping_boundary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Ratchet;
import pl.training.support.SourceDependencies;

/**
 * Reguła darmowej dostawy: standard darmowy od 200,00 zł włącznie, ekspres zawsze płatny.
 * Zachowanie jest takie samo w start i w rozwiązaniu. Zmienia się tylko to, co moduł zamówień wie o wysyłce.
 */
abstract class FreeShippingContractTest {

    /** Hook wariantu: {@code new <wariant>.ShopApp()}. */
    protected abstract Checkout newCheckout();

    /** Hook wariantu: pakiet wariantu dla {@code SourceDependencies}. */
    protected abstract String variantPackage();

    /** Hook wariantu: typy wysyłki inne niż {@code shipping.Shipping}, których używają zamówienia (zapadka). */
    protected abstract Set<String> knownBoundaryViolations();

    private final Checkout checkout = newCheckout();

    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), "oczekiwano " + expected + ", jest " + actual);
    }

    private OrderSummary standard(String goods) {
        return checkout.summarize(new BigDecimal(goods), Delivery.STANDARD);
    }

    @Nested
    @DisplayName("opłata za dostawę")
    class Fee {
        @Test
        @DisplayName("199,99 zł - dostawa standardowa płatna 14,99 zł")
        void belowThresholdPaysStandardFee() {
            OrderSummary summary = standard("199.99");
            assertAmount("14.99", summary.shippingFee());
            assertAmount("214.98", summary.total());
        }

        /** Łapie `>` zamiast `>=` przy przenoszeniu porównania do modułu wysyłki. */
        @Test
        @DisplayName("dokładnie 200,00 zł - dostawa darmowa (próg włącznie)")
        void exactlyThresholdShipsFree() {
            OrderSummary summary = standard("200.00");
            assertAmount("0.00", summary.shippingFee());
            assertAmount("200.00", summary.total());
        }

        @Test
        @DisplayName("powyżej progu dostawa standardowa jest darmowa")
        void aboveThresholdShipsFree() {
            assertAmount("0.00", standard("350.00").shippingFee());
        }

        /** Łapie uproszczenie warunków, w którym próg sprawdzany jest przed rodzajem dostawy. */
        @Test
        @DisplayName("ekspres jest płatny także powyżej progu")
        void expressIsNeverFree() {
            assertAmount("24.99", checkout.summarize(new BigDecimal("250.00"), Delivery.EXPRESS).shippingFee());
        }

        @Test
        @DisplayName("ekspres poniżej progu kosztuje 24,99 zł")
        void expressBelowThreshold() {
            OrderSummary summary = checkout.summarize(new BigDecimal("50.00"), Delivery.EXPRESS);
            assertAmount("24.99", summary.shippingFee());
            assertAmount("74.99", summary.total());
        }
    }

    @Nested
    @DisplayName("komunikat „brakuje do darmowej dostawy”")
    class Missing {
        @Test
        @DisplayName("przy 150,00 zł brakuje 50,00 zł")
        void missingBelowThreshold() {
            assertAmount("50.00", checkout.missingForFreeShipping(new BigDecimal("150.00")));
        }

        /** Komunikat i opłata to ta sama reguła: na progu obie mówią „darmowa”. */
        @Test
        @DisplayName("na progu i powyżej nie brakuje nic")
        void nothingMissingFromThreshold() {
            assertAmount("0", checkout.missingForFreeShipping(new BigDecimal("200.00")));
            assertAmount("0", checkout.missingForFreeShipping(new BigDecimal("420.00")));
        }
    }

    @Nested
    @DisplayName("granica modułów")
    class Boundary {
        @Test
        @DisplayName("zamówienia używają z wysyłki tylko Shipping - reszta to znany stan bazowy")
        void ordersUseOnlyShippingEntryPoint() {
            Set<String> violations = SourceDependencies.ofPackage(variantPackage())
                    .typeViolations(Map.of("orders", Set.of("shipping.Shipping")));
            Ratchet.check(violations, knownBoundaryViolations());
        }

        @Test
        @DisplayName("wysyłka nie zależy od zamówień")
        void shippingDoesNotDependOnOrders() {
            assertFalse(SourceDependencies.ofPackage(variantPackage()).dependencies().contains("shipping -> orders"));
        }
    }
}
