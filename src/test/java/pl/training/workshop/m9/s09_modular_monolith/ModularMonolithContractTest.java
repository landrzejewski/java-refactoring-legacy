package pl.training.workshop.m9.s09_modular_monolith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Approvals;
import pl.training.support.SourceDependencies;
import pl.training.support.Sources;

/**
 * Kontrakt podziału ShopLegacy (slajd 9.9): po każdym etapie - pakiety, dane, komunikacja, ochrona granic -
 * testy charakteryzujące dają wynik identyczny ze starym systemem. Wszystkie warianty porównujemy z jednym
 * plikiem {@code m9-s09-shop-day.txt}.
 *
 * <p>Testy struktury opisują, jak wyglądają zależności modułu lojalności po każdym etapie. Hooki mówią,
 * czego oczekujemy w danym kroku - ich wartości są „mapą zależności” z README.
 */
abstract class ModularMonolithContractTest {
    static final Clock CLOCK = Clock.fixed(Instant.parse("2026-03-14T10:15:00Z"), ZoneId.of("Europe/Warsaw"));
    static final String SCENE = "pl.training.workshop.m9.s09_modular_monolith";

    private final StringBuilder out = new StringBuilder();
    private ShopOperations shop;

    /** Hook wariantu: wyczyść stan statyczny wariantu i utwórz sklep ({@code ShopManager.resetAll(); new ShopManager(clock)}). */
    protected abstract ShopOperations newShop(Clock clock);

    /** Hook wariantu: pakiet Javy wariantu, np. {@code SCENE + ".step2"}. */
    protected abstract String variantPackage();

    /** Cykle między modułami widoczne w kodzie w danym kroku. */
    protected Set<String> expectedCycles() {
        return Set.of();
    }

    /** Typy innych modułów, których używa moduł {@code loyalty} w danym kroku (w start modułów jeszcze nie ma). */
    protected Set<String> expectedLoyaltyDependencies() {
        return Set.of();
    }

    @BeforeEach
    void freshShop() {
        shop = newShop(CLOCK);
    }

    @Test
    @DisplayName("jeden dzień sklepu daje wynik identyczny z zatwierdzonym (golden master)")
    void oneDayOfShopMatchesGoldenMaster() {
        shop.addProduct("BOOK-1", "Refaktoryzacja", 89.00, 2, 20);
        shop.addProduct("PHONE-1", "Telefon", 1299.99, 1, 4);
        shop.addProduct("CABLE-1", "Kabel USB", 19.90, 0, 50);
        shop.addProduct("MUG-1", "Kubek", 24.50, 0, 3);
        shop.registerCustomer("C1", "Anna", "anna@example.com", "600100200", 0, 2);
        shop.registerCustomer("C2", "Bartek", "bartek@example.com", "", 1, 12);
        shop.registerCustomer("C3", "Firma Sp. z o.o.", "biuro@firma.example", null, 2, 0);
        shop.registerCustomer("C4", "Celina", "celina@example.com", null, 0, 9);

        String o1 = log("placeOrder C1 book x1", shop.placeOrder("C1", new String[]{"BOOK-1"}, new int[]{1}, false, false));
        String o2 = log("placeOrder C2 phone x1 express",
                shop.placeOrder("C2", new String[]{"PHONE-1"}, new int[]{1}, true, false));
        String o3 = log("placeOrder C3 cable x11", shop.placeOrder("C3", new String[]{"CABLE-1"}, new int[]{11}, false, false));
        String o4 = log("placeOrder C1 cable x10 + mug x1 gift",
                shop.placeOrder("C1", new String[]{"CABLE-1", "MUG-1"}, new int[]{10, 1}, false, true));
        String o5 = log("placeOrder C4 book x3", shop.placeOrder("C4", new String[]{"BOOK-1"}, new int[]{3}, false, false));
        log("placeOrder unknown customer", shop.placeOrder("C9", new String[]{"BOOK-1"}, new int[]{1}, false, false));
        log("placeOrder out of stock", shop.placeOrder("C1", new String[]{"PHONE-1"}, new int[]{9}, false, false));
        log("placeOrder empty", shop.placeOrder("C1", new String[0], new int[0], false, false));

        log("pay " + o1, shop.pay(o1, "4111111111111111"));
        log("pay " + o2, shop.pay(o2, "4222222222222222"));
        log("pay " + o3 + " declined", shop.pay(o3, "4000000000000000"));
        log("pay " + o2 + " again", shop.pay(o2, "4222222222222222"));
        log("pay " + o4, shop.pay(o4, "4111111111111111"));
        log("pay " + o5 + " (C4: 9. zamowienie)", shop.pay(o5, "4333333333333333"));
        String o6 = log("placeOrder C4 book x3 (juz staly klient)",
                shop.placeOrder("C4", new String[]{"BOOK-1"}, new int[]{3}, false, false));
        log("pay " + o6, shop.pay(o6, "4333333333333333"));

        log("ship " + o1, shop.ship(o1));
        log("ship " + o2, shop.ship(o2));
        log("ship " + o5, shop.ship(o5));
        log("ship " + o3 + " unpaid", shop.ship(o3));
        log("cancel " + o3, shop.cancel(o3, "4000000000000000"));
        log("cancel " + o4 + " paid", shop.cancel(o4, "4111111111111111"));
        log("cancel " + o1 + " shipped", shop.cancel(o1, "4111111111111111"));

        log("return " + o2 + " day 3", String.valueOf(shop.returnItem(o2, "PHONE-1", 1, 3, "4222222222222222")));
        log("return " + o1 + " day 20", String.valueOf(shop.returnItem(o1, "BOOK-1", 1, 20, "4111111111111111")));
        log("return " + o1 + " day 31", String.valueOf(shop.returnItem(o1, "BOOK-1", 1, 31, "4111111111111111")));
        log("return " + o5 + " day 5", String.valueOf(shop.returnItem(o5, "BOOK-1", 1, 5, "4333333333333333")));

        log("invoice " + o1, shop.issueInvoice(o1));
        log("invoice " + o2, shop.issueInvoice(o2));
        log("invoice " + o3 + " cancelled", shop.issueInvoice(o3));

        for (String customer : List.of("C1", "C2", "C3", "C4")) {
            log("points " + customer, String.valueOf(shop.points(customer)));
        }
        section("MAIL", shop.mailbox());
        section("GATEWAY", shop.gatewayLog());
        section("AUDIT", shop.audit());
        section("PRODUCTS", shop.products());
        section("INVOICES", shop.invoices());
        out.append("== REPORT\n").append(shop.dailyReport());

        Approvals.verify("m9-s09-shop-day.txt", out.toString());
    }

    /**
     * Pułapka etapu „komunikacja”: punkty liczy się według liczby zamówień SPRZED płatności. Zdarzenie
     * opublikowane na końcu {@code pay} (po zwiększeniu licznika zamówień) podwoiłoby punkty już za 10. zamówienie
     * klienta, który ma za sobą 9 zamówień.
     */
    @Test
    @DisplayName("klient z 9 zamówieniami dostaje za płatność punkty pojedyncze, dopiero za następną podwójne")
    void regularCustomerThresholdCountsOrdersBeforePayment() {
        shop.addProduct("BOOK-1", "Refaktoryzacja", 89.00, 2, 20);
        shop.registerCustomer("C4", "Celina", "celina@example.com", null, 0, 9);

        shop.pay(shop.placeOrder("C4", new String[]{"BOOK-1"}, new int[]{3}, false, false), "4333333333333333");
        assertEquals(26, shop.points("C4"), "267.00 zł przy 9 zamówieniach: 26 pkt, bez podwojenia");

        shop.pay(shop.placeOrder("C4", new String[]{"BOOK-1"}, new int[]{3}, false, false), "4333333333333333");
        assertEquals(26 + 2 * 25, shop.points("C4"), "253.65 zł po rabacie stałego klienta: 25 pkt x 2");
    }

    @Test
    @DisplayName("stara publiczna klasa LoyaltyService zostaje (fasada dla klientów spoza repozytorium)")
    void oldLoyaltyServiceStaysPublic() throws Exception {
        Class<?> facade = Class.forName(variantPackage() + ".LoyaltyService");
        assertTrue(Modifier.isPublic(facade.getModifiers()));
        assertEquals(int.class, facade.getMethod("points", String.class).getReturnType());
    }

    @Nested
    @DisplayName("mapa zależności")
    class DependencyMap {
        @Test
        @DisplayName("cykle między modułami są takie, jak opisuje README dla tego kroku")
        void cyclesAreAsExpected() {
            assertEquals(expectedCycles(), SourceDependencies.ofPackage(variantPackage()).cycles());
        }

        @Test
        @DisplayName("moduł lojalności używa dokładnie tych typów innych modułów, które opisuje README")
        void loyaltyDependenciesAreAsExpected() {
            Set<String> actual = SourceDependencies.ofPackage(variantPackage()).foreignTypes().stream()
                    .filter(entry -> entry.startsWith("loyalty uses "))
                    .map(entry -> entry.substring("loyalty uses ".length()))
                    .collect(Collectors.toCollection(TreeSet::new));
            assertEquals(new TreeSet<>(expectedLoyaltyDependencies()), actual);
        }

        /**
         * Heurystyka nazw (slajd 9.9): wspólny pakiet ma być mały i bez reguł biznesowych. Łapie naiwny ruch
         * „reguła punktów jest potrzebna w zamówieniach i zwrotach, więc dajmy {@code PointsPolicy} do common”.
         */
        @Test
        @DisplayName("pakiet common nie zawiera klas reguł biznesowych")
        void commonHasNoBusinessRules() throws IOException {
            Path common = Sources.dirOf(variantPackage()).resolve("common");
            if (!Files.isDirectory(common)) {
                return; // start: jeszcze nie ma pakietów według obszarów
            }
            try (Stream<Path> files = Files.walk(common)) {
                List<String> suspicious = files.map(path -> path.getFileName().toString())
                        .filter(name -> name.matches(
                                ".*(Policy|Rule|Discount|Points|Loyalty|Price|Pricing|Tax|Calculator|Service)\\w*\\.java"))
                        .toList();
                assertEquals(List.of(), suspicious, "klasy z regułami należą do modułu, który jest ich właścicielem");
            }
        }
    }

    private String log(String operation, String result) {
        out.append(operation).append(" -> ").append(result).append('\n');
        return result;
    }

    private void section(String name, List<String> lines) {
        out.append("== ").append(name).append('\n');
        lines.forEach(line -> out.append(line).append('\n'));
    }
}
