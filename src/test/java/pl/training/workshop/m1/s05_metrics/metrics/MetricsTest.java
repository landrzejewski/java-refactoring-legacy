package pl.training.workshop.m1.s05_metrics.metrics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m1.s05_metrics.metrics.ChangeCoupling.CoupledPair;
import pl.training.workshop.m1.s05_metrics.metrics.HotspotRanking.Hotspot;

/** Metryki sprzężenia, spójności i historii zmian (slajd 1.5). Część kontraktu sceny, nie wariantów. */
@DisplayName("m1/s05 metryki")
class MetricsTest {
    private static final String P = "src/main/java/pl/shop/";
    private static final String PRICE_LIST = P + "pricing/PriceList.java";
    private static final String ORDER_SERVICE = P + "orders/OrderService.java";
    private static final String TAX_TABLES = P + "tax/TaxTables.java";
    private static final String CART_BANNER = P + "cart/CartBanner.java";
    private static final String CHECKOUT_SHIPPING = P + "checkout/CheckoutShipping.java";
    private static final String INVOICE_ISSUER = P + "invoices/InvoiceIssuer.java";

    /** Złożoność z narzędzia (suma V(G) metod pliku). TaxTables jest najbardziej złożony - i nikt go nie zmienia. */
    private static final Map<String, Integer> COMPLEXITY = Map.of(
            PRICE_LIST, 3, ORDER_SERVICE, 25, TAX_TABLES, 40,
            CART_BANNER, 4, CHECKOUT_SHIPPING, 5, INVOICE_ISSUER, 11);

    private static String shopLog() {
        try (InputStream in = MetricsTest.class.getResourceAsStream("/m1/git-log-shop.txt")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Nested
    @DisplayName("niestabilność I = Ce / (Ca + Ce)")
    class Instability {
        @Test
        @DisplayName("moduł, od którego wiele zależy, a on od niczego: I = 0 (zmiana ma szeroki zasięg)")
        void stableModule() {
            assertEquals(0.0, Coupling.instability(12, 0));
        }

        @Test
        @DisplayName("Ca = 1, Ce = 3: I = 0.75")
        void mostlyUnstable() {
            assertEquals(0.75, Coupling.instability(1, 3));
        }

        @Test
        @DisplayName("moduł bez zależności: niestabilność nieokreślona, a nie 0")
        void undefinedWithoutDependencies() {
            assertThrows(IllegalArgumentException.class, () -> Coupling.instability(0, 0));
        }
    }

    @Nested
    @DisplayName("LCOM (Chidamber, Kemerer)")
    class Lcom {
        @Test
        @DisplayName("dwie grupy metod na rozłącznych polach: P = 4, Q = 2, LCOM = 2")
        void twoDisjointGroups() {
            Map<String, Set<String>> fields = Map.of(
                    "price", Set.of("catalog"),
                    "changePrice", Set.of("catalog"),
                    "addPoints", Set.of("points"),
                    "redeem", Set.of("points"));
            assertEquals(2, Cohesion.lcom(fields));
        }

        @Test
        @DisplayName("wszystkie metody na wspólnym polu: wynik ujemny zastąpiony zerem")
        void cohesiveClassIsZero() {
            Map<String, Set<String>> fields = Map.of(
                    "a", Set.of("orders"), "b", Set.of("orders"), "c", Set.of("orders", "clock"));
            assertEquals(0, Cohesion.lcom(fields));
        }
    }

    @Nested
    @DisplayName("punkty zapalne: zmiany x złożoność")
    class Hotspots {
        private final List<Hotspot> ranking = HotspotRanking.from(shopLog(), COMPLEXITY);

        @Test
        @DisplayName("pierwszy hotspot: złożony i często zmieniany OrderService (8 x 25)")
        void complexAndChangedIsFirst() {
            assertEquals(new Hotspot(ORDER_SERVICE, 8, 25), ranking.getFirst());
        }

        /** Łapie ranking według samej liczby zmian (wtedy PriceList byłby pierwszy). */
        @Test
        @DisplayName("najczęściej zmieniany, ale prosty PriceList (12 zmian) nie jest pierwszym hotspotem")
        void frequentButSimpleIsNotFirst() {
            Hotspot priceList = ranking.stream().filter(h -> h.file().equals(PRICE_LIST)).findFirst().orElseThrow();
            assertEquals(12, priceList.changes());
            assertTrue(ranking.indexOf(priceList) > 0);
        }

        /** Łapie ranking według samej złożoności (wtedy TaxTables byłby pierwszy). */
        @Test
        @DisplayName("najbardziej złożony, ale nigdy niezmieniany TaxTables nie jest hotspotem")
        void complexButUnchangedIsNotHotspot() {
            assertFalse(ranking.stream().anyMatch(h -> h.file().equals(TAX_TABLES)));
        }
    }

    @Nested
    @DisplayName("współzmienność (change coupling)")
    class ChangeCouplingAnalysis {
        private final List<CoupledPair> pairs = ChangeCoupling.from(shopLog(), 3, 0.5);

        /**
         * CartBanner i CheckoutShipping nie importują się nawzajem, ale zawsze zmieniają się razem - obie zawierają
         * kopię progu darmowej dostawy (m1/ex03). Analiza importów takiej zależności nie wykryje.
         */
        @Test
        @DisplayName("dwa pliki bez wspólnych importów zmieniane zawsze razem -> zgłoszone sprzężenie")
        void alwaysChangedTogetherIsReported() {
            assertEquals(List.of(new CoupledPair(CART_BANNER, CHECKOUT_SHIPPING, 4, 1.0)), pairs);
        }

        @Test
        @DisplayName("PriceList i OrderService: 4 wspólne commity, ale stopień 0.4 - poniżej progu")
        void occasionalCoChangeIsNotReported() {
            List<CoupledPair> loose = ChangeCoupling.from(shopLog(), 3, 0.0);
            CoupledPair pair = loose.stream().filter(p -> p.first().equals(ORDER_SERVICE)
                    && p.second().equals(PRICE_LIST)).findFirst().orElseThrow();
            assertEquals(4, pair.sharedCommits());
            assertEquals(0.4, pair.degree(), 1e-9);
        }
    }
}
