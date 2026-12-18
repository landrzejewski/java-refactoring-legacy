package pl.training.workshop.m4.s11_basic_sequence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Supplier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Approvals;
import pl.training.support.EventLog;

/**
 * Krok 1 sekwencji ze slajdu „Kolejność stosowania podstawowych technik”: testy charakteryzujące napisane
 * PRZED pierwszą zmianą. Utrwalają to, co {@code placeOrder} robi dziś - sumy, skutki w bramce i poczcie
 * razem z kolejnością, komunikaty błędów - także zachowania dyskusyjne (punkt 2.7).
 */
abstract class CheckoutCharacterizationTest {
    private final EventLog log = new EventLog();
    private boolean declineNextPayment;
    private ShopCheckout shop;

    protected abstract ShopCheckout newCheckout(PaymentGateway gateway, Mailer mailer);

    @BeforeEach
    void setUp() {
        PaymentGateway gateway = (customerId, amount) -> {
            if (declineNextPayment) {
                declineNextPayment = false;
                log.record("charge DECLINED " + customerId + " " + amount);
                return false;
            }
            log.record("charge " + customerId + " " + amount);
            return true;
        };
        shop = newCheckout(gateway, (to, subject, body) -> log.record("mail " + to + " | " + subject + " | " + body));
        shop.addProduct("KAWA", "Kawa ziarnista 1 kg", new BigDecimal("89.90"), 20);
        shop.addProduct("KUBEK", "Kubek termiczny", new BigDecimal("24.50"), 6);
        shop.addProduct("EKSPRES", "Ekspres przelewowy", new BigDecimal("349.00"), 3);
        shop.addCustomer("K-1", "anna@example.com");
        shop.addCustomer("K-2", "jan@example.com");
    }

    private String order(String customerId, String coupon, Object... skuAndQuantity) {
        List<String> skus = new java.util.ArrayList<>();
        List<Integer> quantities = new java.util.ArrayList<>();
        for (int i = 0; i < skuAndQuantity.length; i += 2) {
            skus.add((String) skuAndQuantity[i]);
            quantities.add((Integer) skuAndQuantity[i + 1]);
        }
        return shop.placeOrder(customerId, skus, quantities, coupon);
    }

    @Nested
    @DisplayName("sumy")
    class Totals {
        @Test
        @DisplayName("zwykłe zamówienie poniżej 200 zł: dostawa 14.99, kolejność: płatność, potwierdzenie")
        void smallOrderPaysShipping() {
            assertEquals("ZAM-1", order("K-1", null, "KAWA", 1, "KUBEK", 1));
            assertEquals(List.of(
                    "charge K-1 129.39",
                    "mail anna@example.com | Zamówienie ZAM-1 | Do zapłaty 129.39 zł, w tym dostawa 14.99 zł"),
                    log.events());
        }

        @Test
        @DisplayName("od 200 zł dostawa gratis (granica włącznie)")
        void freeShippingFromTwoHundred() {
            shop.addProduct("ZESTAW", "Zestaw degustacyjny", new BigDecimal("200.00"), 5);
            order("K-1", null, "ZESTAW", 1);
            assertEquals("charge K-1 200.00", log.events().getFirst());
        }

        @Test
        @DisplayName("od 10 sztuk rabat 5% przed dostawą")
        void wholesaleDiscountFromTenItems() {
            order("K-1", null, "KAWA", 10);
            assertEquals("charge K-1 854.05", log.events().getFirst());
        }

        @Test
        @DisplayName("9 sztuk: bez rabatu")
        void nineItemsNoDiscount() {
            order("K-1", null, "KAWA", 9);
            assertEquals("charge K-1 809.10", log.events().getFirst());
        }

        @Test
        @DisplayName("kupon WITAJ20 na pierwsze zamówienie: -20 zł przed liczeniem dostawy")
        void welcomeCouponOnFirstOrder() {
            order("K-1", "WITAJ20", "KAWA", 1);
            assertEquals("charge K-1 84.89", log.events().getFirst());
        }

        /** Kupon obniża sumę przed progiem darmowej dostawy: 210 - 20 = 190, więc dostawa jest płatna. */
        @Test
        @DisplayName("kupon może zepchnąć zamówienie poniżej progu darmowej dostawy")
        void couponCanCostFreeShipping() {
            shop.addProduct("ZESTAW", "Zestaw degustacyjny", new BigDecimal("210.00"), 5);
            order("K-1", "WITAJ20", "ZESTAW", 1);
            assertEquals("charge K-1 204.99", log.events().getFirst());
        }

        @Test
        @DisplayName("kupon na drugie zamówienie jest ignorowany bez błędu")
        void couponIgnoredOnSecondOrder() {
            order("K-1", null, "KUBEK", 1);
            order("K-1", "WITAJ20", "KUBEK", 1);
            assertEquals(List.of("charge K-1 39.49", "charge K-1 39.49"), log.eventsStartingWith("charge"));
            assertEquals(2, shop.ordersOf("K-1"));
        }
    }

    @Nested
    @DisplayName("magazyn")
    class Stock {
        @Test
        @DisplayName("stan spada o zamówioną liczbę, poniżej 5 sztuk mail do magazynu - po płatności, przed potwierdzeniem")
        void lowStockMailBetweenPaymentAndConfirmation() {
            order("K-1", null, "KUBEK", 2);
            assertEquals(4, shop.stockOf("KUBEK"));
            assertEquals(List.of(
                    "charge K-1 63.99",
                    "mail magazyn@shop.example | Niski stan | KUBEK zostało 4",
                    "mail anna@example.com | Zamówienie ZAM-1 | Do zapłaty 63.99 zł, w tym dostawa 14.99 zł"),
                    log.events());
        }

        @Test
        @DisplayName("dokładnie 5 sztuk po zamówieniu: jeszcze bez maila")
        void fiveLeftIsNotLow() {
            order("K-1", null, "KUBEK", 1);
            assertEquals(5, shop.stockOf("KUBEK"));
            assertEquals(0, log.count("mail magazyn"));
        }
    }

    @Nested
    @DisplayName("błędy")
    class Errors {
        private void assertRejected(Class<? extends RuntimeException> type, String message, Supplier<String> call) {
            RuntimeException error = assertThrows(type, call::get);
            assertEquals(message, error.getMessage());
            assertEquals(List.of(), log.eventsStartingWith("mail"));
        }

        @Test
        @DisplayName("puste zamówienie")
        void emptyOrder() {
            assertRejected(IllegalArgumentException.class, "puste zamówienie", () -> order("K-1", null));
        }

        @Test
        @DisplayName("nieznany klient")
        void unknownCustomer() {
            assertRejected(IllegalArgumentException.class, "nieznany klient K-9", () -> order("K-9", null, "KAWA", 1));
        }

        @Test
        @DisplayName("nieznany produkt: błąd bez obciążenia, nawet gdy wcześniejsze pozycje są poprawne")
        void unknownProduct() {
            assertRejected(IllegalArgumentException.class, "nieznany produkt HERBATA",
                    () -> order("K-1", null, "KAWA", 1, "HERBATA", 1));
            assertEquals(List.of(), log.events());
            assertEquals(20, shop.stockOf("KAWA"));
        }

        @Test
        @DisplayName("za mało towaru: błąd bez obciążenia")
        void outOfStock() {
            assertRejected(IllegalStateException.class, "brak towaru EKSPRES", () -> order("K-1", null, "EKSPRES", 4));
            assertEquals(List.of(), log.events());
        }

        /** Odmowa płatności nie zużywa numeru zamówienia, nie zmienia stanów ani licznika zamówień klienta. */
        @Test
        @DisplayName("odmowa płatności: stan i licznik bez zmian, numer zamówienia nie przepada")
        void declinedPayment() {
            declineNextPayment = true;
            assertRejected(IllegalStateException.class, "płatność odrzucona dla K-2", () -> order("K-2", null, "KUBEK", 3));
            assertEquals(6, shop.stockOf("KUBEK"));
            assertEquals(0, shop.ordersOf("K-2"));
            assertEquals("ZAM-1", order("K-2", null, "KUBEK", 3));
        }
    }

    /** Wynik wzorcowy jednego dnia sklepu: wszystkie skutki, wspólny plik dla start i każdego kroku. */
    @Test
    @DisplayName("golden master: dzień sklepu")
    void goldenMasterDay() {
        StringBuilder day = new StringBuilder();
        day.append(order("K-1", "WITAJ20", "KAWA", 2, "KUBEK", 1)).append('\n');
        day.append(order("K-2", null, "EKSPRES", 1, "KUBEK", 3)).append('\n');
        declineNextPayment = true;
        try {
            order("K-2", null, "KAWA", 12);
        } catch (IllegalStateException e) {
            day.append("błąd: ").append(e.getMessage()).append('\n');
        }
        day.append(order("K-2", "WITAJ20", "KAWA", 12)).append('\n');
        day.append(order("K-1", null, "EKSPRES", 2)).append('\n');
        log.events().forEach(event -> day.append(event).append('\n'));
        day.append("stany: KAWA=").append(shop.stockOf("KAWA")).append(" KUBEK=").append(shop.stockOf("KUBEK"))
                .append(" EKSPRES=").append(shop.stockOf("EKSPRES")).append('\n');
        day.append("zamówienia: K-1=").append(shop.ordersOf("K-1")).append(" K-2=").append(shop.ordersOf("K-2"));
        Approvals.verify("m4-s11-checkout-day.txt", day.toString());
    }
}
