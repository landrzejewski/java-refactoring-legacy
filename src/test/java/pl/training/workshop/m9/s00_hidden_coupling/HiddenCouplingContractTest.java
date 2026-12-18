package pl.training.workshop.m9.s00_hidden_coupling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Approvals;
import pl.training.support.EventLog;
import pl.training.support.SourceDependencies;

/**
 * Scena diagnostyczna: kod sklepu jest taki sam w każdym kroku, kroki dokładają tylko narzędzia
 * (mapę sprzężeń i macierz dostępu do tabel). Dlatego:
 * <ul>
 *   <li>testy zachowania i demonstracje sprzężeń przechodzą w każdym wariancie,</li>
 *   <li>testy żywej dokumentacji działają od kroku, w którym dokumentacja powstaje ({@link #documentationLevel()});
 *       we wcześniejszych wariantach są pomijane z komunikatem, w którym kroku się pojawią.</li>
 * </ul>
 */
abstract class HiddenCouplingContractTest {
    private static final List<String> ALL_TABLES = List.of("customers", "loyalty_points", "orders", "products");

    private final EventLog log = new EventLog();
    private final PaymentGateway gateway = (orderId, amount) -> log.record("charge " + orderId + " " + amount);
    private final Database db = new Database();

    /** Hook wariantu: {@code new <wariant>.ShopApp(db, gateway)}. */
    protected abstract Shop newShop(Database db, PaymentGateway gateway);

    /** Hook wariantu: pakiet wariantu dla {@code SourceDependencies}. */
    protected abstract String variantPackage();

    /** 0 - brak dokumentacji, 1 - sprzężenia przez kod, 2 - plus macierz tabel, 3 - wszystkie postacie sprzężeń. */
    protected int documentationLevel() {
        return 0;
    }

    /** Hook wariantu: {@code new <wariant>.CouplingMap()} (od kroku 1). */
    protected CouplingDocumentation documentation() {
        return null;
    }

    /** Sklep z dwoma produktami i dwoma klientami; drugi klient nie należy do programu lojalnościowego. */
    private Shop shop() {
        Shop shop = newShop(db, gateway);
        shop.addProduct("KEY-01", "Klawiatura", new BigDecimal("149.00"), new BigDecimal("0.23"), 10);
        shop.addProduct("BOOK-7", "Refaktoryzacja", new BigDecimal("89.00"), new BigDecimal("0.05"), 5);
        shop.registerCustomer("C1", "anna@example.com", true);
        shop.registerCustomer("C2", "jan@example.com", false);
        return shop;
    }

    /** Wszystkie scenariusze: zamówienie, płatność, raport. Po nim dziennik bazy obejmuje każdy dostęp do tabel. */
    private Shop fullDay() {
        Shop shop = shop();
        String paid = shop.placeOrder("C1", "KEY-01", 2);
        shop.placeOrder("C2", "BOOK-7", 1);
        shop.pay(paid);
        shop.dailyReport();
        return shop;
    }

    private SourceDependencies dependencies() {
        return SourceDependencies.ofPackage(variantPackage());
    }

    @Nested
    @DisplayName("zachowanie sklepu - identyczne w każdym kroku")
    class Behaviour {
        @Test
        @DisplayName("płatność obciąża kartę, nalicza punkty i oznacza zamówienie jako opłacone")
        void paymentChargesAwardsPointsAndMarksOrderPaid() {
            Shop shop = shop();
            String id = shop.placeOrder("C1", "KEY-01", 2);
            shop.pay(id);
            assertEquals(List.of("charge O-1 298.00"), log.events());
            assertEquals(29, db.select("loyalty_points", "C1").get("points"));
            assertEquals("P", db.select("orders", id).get("status"));
            assertEquals(8, db.select("products", "KEY-01").get("stock"));
        }

        @Test
        @DisplayName("raport dnia wymienia zamówienia, sumę opłaconych i VAT")
        void dailyReportListsOrdersAndPaidTotals() {
            Shop shop = shop();
            String id = shop.placeOrder("C1", "KEY-01", 2);
            shop.placeOrder("C2", "BOOK-7", 1);
            shop.pay(id);
            assertEquals("""
                    O-1;C1;PAID;298.00
                    O-2;C2;NEW;89.00
                    paid orders: 1, total: 298.00, vat: 68.54
                    """, shop.dailyReport());
        }
    }

    /**
     * Demonstracje: testy niczego nie naprawiają, pokazują sprzężenia z tabeli „Postacie sprzężenia”.
     * Przechodzą w każdym wariancie, bo scena nie przebudowuje kodu - tylko go opisuje.
     */
    @Nested
    @DisplayName("sprzężenia niewidoczne w importach (demonstracje)")
    class Demonstrations {
        @Test
        @DisplayName("raport grafu importów: to wszystko, co widzi analiza kodu")
        void importGraphReport() {
            String report = dependencies().foreignTypes().stream().collect(Collectors.joining("\n"));
            Approvals.verify("m9-s00-import-graph.txt", report);
        }

        @Test
        @DisplayName("analiza importów nie widzi żadnej zależności płatności i raportów od zamówień, choć obie używają tabeli orders")
        void importAnalysisSeesNoDependencyBetweenPaymentsReportsAndOrders() {
            Set<String> dependencies = dependencies().dependencies();
            assertEquals(Set.of("orders -> catalog", "payments -> loyalty", "reports -> catalog"), dependencies);
            assertFalse(dependencies.contains("payments -> orders"));
            assertFalse(dependencies.contains("reports -> orders"));
            assertFalse(dependencies.contains("payments -> reports") || dependencies.contains("reports -> payments"));

            fullDay();
            assertTrue(db.accessLog().containsAll(Set.of("payments writes orders", "reports reads orders")),
                    db.accessLog().toString());
        }

        /**
         * Moduł zamówień zmienia wewnętrzny kod statusu ({@code "P"} na {@code "PAID"}). Test symuluje to, zmieniając
         * dane tak, jak zrobiłaby to migracja. Raport, który nie importuje zamówień, przestaje liczyć opłacone.
         */
        @Test
        @DisplayName("zmiana kodu statusu w module zamówień psuje raport, choć raport nie importuje zamówień")
        void statusCodeChangeInOrdersBreaksReportWithoutImport() {
            Shop shop = shop();
            String id = shop.placeOrder("C1", "KEY-01", 2);
            shop.pay(id);
            assertTrue(shop.dailyReport().contains("paid orders: 1"));

            db.update("orders", id, "status", "PAID"); // „wewnętrzna” zmiana modułu zamówień

            String report = shop.dailyReport();
            assertTrue(report.contains("O-1;C1;?PAID;298.00"), report);
            assertTrue(report.contains("paid orders: 0"), report);
        }

        /**
         * Sprzężenie czasowe: płatność czeka na program lojalnościowy. Wyjątek lojalności po obciążeniu karty
         * zostawia klienta obciążonego, a zamówienie nieopłacone (slajd 9.8: częściowe skutki).
         */
        @Test
        @DisplayName("wyjątek programu lojalnościowego przerywa płatność po obciążeniu karty")
        void loyaltyFailureAbortsPaymentAfterCharge() {
            Shop shop = shop();
            String id = shop.placeOrder("C2", "BOOK-7", 1);

            var error = assertThrows(IllegalStateException.class, () -> shop.pay(id));

            assertEquals("customer C2 is not a loyalty member", error.getMessage());
            assertEquals(List.of("charge O-1 89.00"), log.events());
            assertEquals("N", db.select("orders", id).get("status"));
            assertNull(db.select("loyalty_points", "C2"));
        }

        @Test
        @DisplayName("wspólny Product widać tylko jako zależność od katalogu - nie widać, której części używa każdy moduł")
        void sharedProductVisibleOnlyAsDependencyOnCatalog() {
            Set<String> types = dependencies().foreignTypes();
            assertTrue(types.contains("orders uses catalog.Product"), types.toString());
            assertTrue(types.contains("reports uses catalog.Product"), types.toString());
        }
    }

    @Nested
    @DisplayName("żywa dokumentacja sprzężeń")
    class LivingDocumentation {
        @Test
        @DisplayName("sprzężenia przez kod w mapie są dokładnie tym, co pokazuje graf importów")
        void codeCouplingsMatchImportGraph() {
            assumeTrue(documentationLevel() >= 1, "mapa sprzężeń powstaje w step1");
            assertEquals(dependencies().dependencies(), pairs(Coupling.Kind.CODE));
        }

        @Test
        @DisplayName("macierz dostępu do tabel zgadza się z dziennikiem bazy po wszystkich scenariuszach")
        void tableAccessMatrixMatchesObservedAccess() {
            assumeTrue(documentationLevel() >= 2, "macierz dostępu do tabel powstaje w step2");
            fullDay();
            assertEquals(new TreeSet<>(documentation().tableAccess()), db.accessLog());
        }

        @Test
        @DisplayName("każda tabela ma jednego właściciela i właściciel do niej zapisuje")
        void everyTableHasOneOwnerWhoWritesIt() {
            assumeTrue(documentationLevel() >= 2, "właściciele tabel pojawiają się w step2");
            Map<String, String> owners = documentation().tableOwners();
            assertEquals(new TreeSet<>(ALL_TABLES), new TreeSet<>(owners.keySet()));
            owners.forEach((table, owner) -> assertTrue(
                    documentation().tableAccess().contains(owner + " writes " + table), table + " -> " + owner));
        }

        @Test
        @DisplayName("każdy dostęp do cudzej tabeli jest wpisany jako sprzężenie przez bazę")
        void everyForeignTableAccessIsDocumentedAsDatabaseCoupling() {
            assumeTrue(documentationLevel() >= 3, "pełna lista sprzężeń powstaje w step3");
            Map<String, String> owners = documentation().tableOwners();
            var derived = new TreeSet<String>();
            for (String access : documentation().tableAccess()) {
                String[] parts = access.split(" ");
                String owner = owners.get(parts[2]);
                if (!parts[0].equals(owner)) {
                    derived.add(parts[0] + " -> " + owner);
                }
            }
            assertEquals(derived, pairs(Coupling.Kind.DATABASE));
        }

        /** Slajd 9: moduły bez wspólnych importów mogą być silniej związane niż moduły, które się importują. */
        @Test
        @DisplayName("lista ujawnia pary modułów sprzężone mimo braku importów")
        void couplingsInvisibleToImportsAreDocumented() {
            assumeTrue(documentationLevel() >= 3, "pełna lista sprzężeń powstaje w step3");
            Set<String> code = pairs(Coupling.Kind.CODE);
            Set<String> hidden = documentation().couplings().stream()
                    .map(Coupling::pair)
                    .filter(pair -> !code.contains(pair))
                    .collect(Collectors.toCollection(TreeSet::new));
            assertEquals(Set.of("loyalty -> customers", "payments -> orders", "reports -> orders"), hidden);
            assertTrue(pairs(Coupling.Kind.TEMPORAL).contains("payments -> loyalty"));
            assertEquals(Set.of("orders -> catalog", "reports -> catalog"), pairs(Coupling.Kind.MODEL));
        }

        private Set<String> pairs(Coupling.Kind kind) {
            return documentation().couplings().stream()
                    .filter(coupling -> coupling.kind() == kind)
                    .map(Coupling::pair)
                    .collect(Collectors.toCollection(TreeSet::new));
        }
    }
}
