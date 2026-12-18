package pl.training.workshop.m5.s10_compatibility_bridge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Rejestr reguł rabatowych: kto dostaje który rabat i dla jakiego typu zarejestrowano każdą regułę.
 * Wspólne dla start i wszystkich kroków. Zamówienia są przekazywane do rejestru jako {@link Order}.
 */
abstract class DiscountRuleContractTest {
    /**
     * Hook wariantu: rejestr z regułami sklepu ({@code register(new WholesaleRule())},
     * {@code register(new LoyaltyRule())}) i regułą zewnętrznego modułu ({@code new PromoModule().install(...)}).
     */
    protected abstract DiscountCatalog newCatalogWithAllRules();

    /** Hook wariantu: {@code WholesaleRule.class}. */
    protected abstract Class<?> wholesaleRuleType();

    /** Hook wariantu: {@code BlackFridayRule.class}. */
    protected abstract Class<?> blackFridayRuleType();

    private BigDecimal discountFor(Order order) {
        return newCatalogWithAllRules().discountFor(order);
    }

    @Nested
    @DisplayName("rabaty według typu zamówienia")
    class Discounts {
        /**
         * Łapie naiwny ruch: interfejs generyczny wprowadzony, zanim rejestr przestał szukać metod {@code apply}
         * refleksją. Rejestr widzi wtedy metodę pomostową {@code apply(Order)} i stosuje regułę hurtową także do
         * zamówienia detalicznego (tu: rzutowanie w metodzie pomostowej kończy się wyjątkiem).
         */
        @Test
        @DisplayName("zamówienie detaliczne NIE dostaje rabatu hurtowego")
        void retailOrderDoesNotGetWholesaleDiscount() {
            assertEquals(new BigDecimal("20.00"), discountFor(new RetailOrder("ZAM-1", new BigDecimal("2000.00"), false)));
        }

        /**
         * Łapie ten sam naiwny ruch od drugiej strony: reguła hurtowa zarejestrowana dwa razy (także przez most
         * {@code apply(Order)}) liczy rabat podwójnie, a most reguły lojalnościowej dostaje zamówienie hurtowe
         * i rzutowanie kończy się wyjątkiem.
         */
        @Test
        @DisplayName("zamówienie hurtowe dostaje rabat hurtowy dokładnie raz i rabat promocyjny")
        void wholesaleOrderGetsWholesaleDiscountOnce() {
            assertEquals(new BigDecimal("120.00"), discountFor(new WholesaleOrder("ZAM-2", new BigDecimal("2000.00"), "5260001246")));
        }

        @Test
        @DisplayName("poniżej 1000 zł zamówienie hurtowe ma tylko rabat promocyjny")
        void wholesaleBelowThresholdGetsOnlyPromo() {
            assertEquals(new BigDecimal("20.00"), discountFor(new WholesaleOrder("ZAM-3", new BigDecimal("999.99"), "5260001246")));
        }

        @Test
        @DisplayName("karta stałego klienta: rabat lojalnościowy i promocyjny")
        void loyaltyCardHolderGetsLoyaltyAndPromo() {
            assertEquals(new BigDecimal("30.00"), discountFor(new RetailOrder("ZAM-4", new BigDecimal("150.00"), true)));
        }
    }

    @Nested
    @DisplayName("rejestracje i zgodność")
    class RegistrationsAndCompatibility {
        @Test
        @DisplayName("każda reguła zarejestrowana dla dokładnie jednego typu zamówienia")
        void everyRuleRegisteredForExactlyOneType() {
            assertEquals(List.of(
                    "BlackFridayRule -> Order",
                    "LoyaltyRule -> RetailOrder",
                    "WholesaleRule -> WholesaleOrder"), newCatalogWithAllRules().registrations());
        }

        /** Usunięcie albo zmiana typu parametru tej metody dałaby skompilowanemu wcześniej PromoModule NoSuchMethodError. */
        @Test
        @DisplayName("stare wejście register(Object) istnieje - zgodność binarna z PromoModule")
        void oldEntryPointStillExists() throws NoSuchMethodException {
            assertNotNull(newCatalogWithAllRules().getClass().getMethod("register", Object.class));
        }

        /**
         * Edukacyjnie: metoda pomostowa powstaje dokładnie wtedy, gdy reguła implementuje interfejs generyczny
         * z typem węższym niż ograniczenie ({@code DiscountRule<WholesaleOrder>}). {@code DiscountRule<Order>}
         * po wymazaniu ma tę samą sygnaturę, więc mostu nie potrzebuje.
         */
        @Test
        @DisplayName("metoda pomostowa apply(Order) jest w pliku klasy dokładnie wtedy, gdy reguła jest generyczna")
        void bridgeMethodAppearsWithGenericInterface() {
            Class<?> wholesale = wholesaleRuleType();
            assertEquals(implementsParameterizedInterface(wholesale), hasBridgeApply(wholesale));
            assertFalse(hasBridgeApply(blackFridayRuleType()));
        }
    }

    static boolean implementsParameterizedInterface(Class<?> type) {
        return Arrays.stream(type.getGenericInterfaces()).anyMatch(ParameterizedType.class::isInstance);
    }

    static boolean hasBridgeApply(Class<?> type) {
        return Arrays.stream(type.getDeclaredMethods())
                .anyMatch(m -> m.getName().equals("apply") && m.isBridge() && m.getParameterTypes()[0] == Order.class);
    }

    static List<String> applyMethods(Class<?> type) {
        return Arrays.stream(type.getDeclaredMethods())
                .filter(m -> m.getName().equals("apply"))
                .map(DiscountRuleContractTest::describe)
                .sorted()
                .toList();
    }

    private static String describe(Method method) {
        return "apply(" + method.getParameterTypes()[0].getSimpleName() + ")" + (method.isBridge() ? " bridge" : "");
    }
}
