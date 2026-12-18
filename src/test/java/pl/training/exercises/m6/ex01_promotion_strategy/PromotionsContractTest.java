package pl.training.exercises.m6.ex01_promotion_strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Rabaty kampanii opisane przed refaktoryzacją. Wspólne dla start (Twój kod) i solution.
 *
 * <pre>
 * | kod           | reguła                                                   |
 * | BLACK_FRIDAY  | 20% koszyka, zaokrąglone do grosza, najwyżej 200.00      |
 * | NEWSLETTER    | 15.00 od koszyka 100.00 włącznie, poniżej 0              |
 * | FIRST_ORDER   | 10% koszyka, tylko gdy klient nie ma wcześniejszych zamówień |
 * | null, "  "    | brak rabatu (0)                                          |
 * | inny          | IllegalArgumentException("unknown campaign: KOD")        |
 * </pre>
 */
abstract class PromotionsContractTest {

    protected abstract Promotions newPromotions();

    private static Order order(String total) {
        return new Order("Z1", new BigDecimal(total), 3);
    }

    private static Order firstOrder(String total) {
        return new Order("Z1", new BigDecimal(total), 0);
    }

    private BigDecimal discount(Order order, String code) {
        return newPromotions().discount(order, code);
    }

    @Nested
    @DisplayName("kampanie")
    class Campaigns {
        @Test
        @DisplayName("Black Friday: 20% koszyka zaokrąglone do grosza")
        void blackFridayTakesTwentyPercent() {
            assertEquals(new BigDecimal("24.69"), discount(order("123.45"), "BLACK_FRIDAY"));
        }

        /** Łapie zamianę kolejności „limit, potem procent” albo pominięcie limitu w strategii. */
        @Test
        @DisplayName("Black Friday: najwyżej 200.00")
        void blackFridayIsCapped() {
            assertEquals(new BigDecimal("200.00"), discount(order("1000.00"), "BLACK_FRIDAY"));
            assertEquals(new BigDecimal("200.00"), discount(order("1500.00"), "BLACK_FRIDAY"));
        }

        /** Łapie {@code > 0} zamiast {@code >= 0} w strategii newslettera. */
        @Test
        @DisplayName("newsletter: 15.00 od koszyka dokładnie 100.00")
        void newsletterAppliesExactlyAtMinimum() {
            assertEquals(new BigDecimal("15.00"), discount(order("100.00"), "NEWSLETTER"));
            assertEquals(BigDecimal.ZERO, discount(order("99.99"), "NEWSLETTER"));
        }

        @Test
        @DisplayName("pierwsze zamówienie: 10% tylko bez wcześniejszych zamówień")
        void firstOrderOnlyForNewCustomers() {
            assertEquals(new BigDecimal("8.00"), discount(firstOrder("80.00"), "FIRST_ORDER"));
            assertEquals(BigDecimal.ZERO, discount(order("80.00"), "FIRST_ORDER"));
        }

        @Test
        @DisplayName("do zapłaty: koszyk minus rabat")
        void amountDueSubtractsDiscount() {
            assertEquals(new BigDecimal("85.00"), newPromotions().amountDue(order("100.00"), "NEWSLETTER"));
        }

        /** Łapie zapamiętanie strategii pierwszej kampanii w polu albo wybór w konstruktorze. */
        @Test
        @DisplayName("jeden serwis liczy po kolei różne kampanie")
        void sameServiceHandlesDifferentCampaigns() {
            Promotions promotions = newPromotions();
            assertEquals(new BigDecimal("40.00"), promotions.discount(firstOrder("200.00"), "BLACK_FRIDAY"));
            assertEquals(new BigDecimal("15.00"), promotions.discount(firstOrder("200.00"), "NEWSLETTER"));
            assertEquals(new BigDecimal("20.00"), promotions.discount(firstOrder("200.00"), "FIRST_ORDER"));
        }
    }

    @Nested
    @DisplayName("brak kodu i kody nieznane")
    class MissingAndUnknown {
        /**
         * Łapie {@code switch (campaignCode)} bez wcześniejszego sprawdzenia: {@code switch} na {@code null}
         * zgłasza NullPointerException, a start zwracał zero.
         */
        @Test
        @DisplayName("brak kodu (null) to brak rabatu, a nie błąd")
        void missingCodeMeansNoDiscount() {
            assertEquals(BigDecimal.ZERO, discount(order("100.00"), null));
        }

        @Test
        @DisplayName("pusty kod to brak rabatu")
        void blankCodeMeansNoDiscount() {
            assertEquals(BigDecimal.ZERO, discount(order("100.00"), "  "));
        }

        @Test
        @DisplayName("nieznany kod: IllegalArgumentException z komunikatem, dopiero przy liczeniu rabatu")
        void unknownCodeFailsWhenDiscountIsCalculated() {
            Promotions promotions = newPromotions();
            var error = assertThrows(IllegalArgumentException.class,
                    () -> promotions.discount(order("100.00"), "SUMMER"));
            assertEquals("unknown campaign: SUMMER", error.getMessage());
        }

        @Test
        @DisplayName("wielkość liter ma znaczenie: newsletter to nieznany kod")
        void codeIsCaseSensitive() {
            var error = assertThrows(IllegalArgumentException.class, () -> discount(order("100.00"), "newsletter"));
            assertEquals("unknown campaign: newsletter", error.getMessage());
        }
    }
}
