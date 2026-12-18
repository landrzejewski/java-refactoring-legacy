package pl.training.exercises.m6.ex05_discount_factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Ceny w koszyku i w ofercie. Wspólne dla start (Twój kod) i solution.
 *
 * <pre>
 * kupon PROC10  -> 10% ceny
 * kupon MINUS15 -> 15 zł, nie mniej niż 0.00
 * stały klient  -> od 10 zamówień: 2% za każde pełne 10 zamówień, najwyżej 10%; najpierw kupon, potem ten rabat
 * </pre>
 */
abstract class PricingContractTest {
    private static final BigDecimal AMOUNT = new BigDecimal("200.00");

    protected abstract Pricing newPricing();

    private static Customer customer(int completedOrders) {
        return new Customer("C1", completedOrders);
    }

    @Nested
    @DisplayName("kupony")
    class Coupons {
        /** Łapie metodę tworzącą o nazwie niezgodnej ze znaczeniem flagi, np. {@code percentage} tworzące rabat kwotowy. */
        @Test
        @DisplayName("PROC10 to 10%, MINUS15 to 15 zł")
        void couponsKeepTheirMeaning() {
            assertEquals(new BigDecimal("180.00"), newPricing().cartTotal(customer(0), AMOUNT, "PROC10"));
            assertEquals(new BigDecimal("185.00"), newPricing().cartTotal(customer(0), AMOUNT, "MINUS15"));
        }

        @Test
        @DisplayName("rabat kwotowy nie schodzi poniżej zera")
        void fixedDiscountStopsAtZero() {
            assertEquals(new BigDecimal("0.00"), newPricing().cartTotal(customer(0), new BigDecimal("10.00"), "MINUS15"));
        }

        @Test
        @DisplayName("bez kuponu cena bez zmian, nieznany kupon to błąd")
        void missingAndUnknownCoupon() {
            assertEquals(AMOUNT, newPricing().cartTotal(customer(0), AMOUNT, null));
            var error = assertThrows(IllegalArgumentException.class,
                    () -> newPricing().cartTotal(customer(0), AMOUNT, "GRATIS"));
            assertEquals("unknown coupon: GRATIS", error.getMessage());
        }
    }

    @Nested
    @DisplayName("rabat stałego klienta")
    class Loyalty {
        /** Reguła jest zapisana w start dwa razy. Łapie fabrykę z {@code > 10} zamiast {@code >= 10}. */
        @Test
        @DisplayName("od dokładnie 10 zamówień: 2%; przy 9 brak rabatu")
        void loyaltyStartsAtTenOrders() {
            assertEquals(new BigDecimal("196.00"), newPricing().cartTotal(customer(10), AMOUNT, null));
            assertEquals(AMOUNT, newPricing().cartTotal(customer(9), AMOUNT, null));
        }

        @Test
        @DisplayName("najwyżej 10%")
        void loyaltyIsCapped() {
            assertEquals(new BigDecimal("180.00"), newPricing().cartTotal(customer(60), AMOUNT, null));
        }

        @Test
        @DisplayName("najpierw kupon, potem rabat stałego klienta")
        void couponBeforeLoyalty() {
            assertEquals(new BigDecimal("177.60"), newPricing().cartTotal(customer(25), AMOUNT, "MINUS15"));
        }

        @Test
        @DisplayName("notka w ofercie: z opisem rabatu albo bez")
        void offerNote() {
            assertEquals("Cena: 192.00 (stały klient -4%)", newPricing().offerNote(customer(25), AMOUNT));
            assertEquals("Cena: 200.00", newPricing().offerNote(customer(9), AMOUNT));
        }
    }
}
