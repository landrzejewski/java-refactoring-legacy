package pl.training.workshop.m7.s10_god_class;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Approvals;

/**
 * Test charakteryzujący klasy Bóg (slajd 7.10, krok 1 kampanii): wyniki, stan tabel i skutki uboczne
 * (poczta, bramka, audyt) w kolejności wystąpienia. Wszystkie warianty porównują się z TYM SAMYM plikiem
 * {@code src/test/resources/approved/m7-s10-god-class.txt}. Scenariusz to ten sam „jeden dzień sklepu”
 * co w {@code ShopManagerGoldenMasterTest}, więc plik jest identyczny z {@code shop-manager.txt}.
 */
abstract class GodClassContractTest {
    private static final Clock FIXED = Clock.fixed(Instant.parse("2026-03-14T10:15:00Z"), ZoneId.of("Europe/Warsaw"));

    private Shop shop;
    private VariantGlobals globals;

    /** Hook wariantu: nowy {@code ShopManager} z danego kroku (konstruktor bezargumentowy - nie zmieniaj). */
    protected abstract Shop newShop();

    @BeforeEach
    void freshShop() {
        shop = newShop();
        globals = new VariantGlobals(shop);
        globals.reset();
        globals.clock(FIXED);
    }

    @AfterEach
    void restoreGlobals() {
        globals.reset();
        globals.clock(Clock.systemDefaultZone());
    }

    private void catalogAndCustomers() {
        shop.addProduct("BOOK-1", "Refaktoryzacja", 89.00, 2, 20);
        shop.addProduct("PHONE-1", "Telefon", 1299.99, 1, 4);
        shop.addProduct("CABLE-1", "Kabel USB", 19.90, 0, 50);
        shop.addProduct("MUG-1", "Kubek", 24.50, 0, 3);
        shop.registerCustomer("C1", "Anna", "anna@example.com", "600100200", 0, 2);
        shop.registerCustomer("C2", "Bartek", "bartek@example.com", "", 1, 12);
        shop.registerCustomer("C3", "Firma Sp. z o.o.", "biuro@firma.example", null, 2, 0);
    }

    @Test
    @DisplayName("jeden dzień sklepu daje zatwierdzony wynik: wyniki, poczta, bramka, audyt, tabele, raport")
    void oneDayOfShopMatchesGoldenMaster() {
        var out = new StringBuilder();
        catalogAndCustomers();
        String o1 = line(out, "placeOrder C1 book x1", shop.placeOrder("C1", new String[]{"BOOK-1"}, new int[]{1}, false, false));
        String o2 = line(out, "placeOrder C2 phone x1 express", shop.placeOrder("C2", new String[]{"PHONE-1"}, new int[]{1}, true, false));
        String o3 = line(out, "placeOrder C3 cable x11", shop.placeOrder("C3", new String[]{"CABLE-1"}, new int[]{11}, false, false));
        String o4 = line(out, "placeOrder C1 cable x10 + mug x1 gift",
                shop.placeOrder("C1", new String[]{"CABLE-1", "MUG-1"}, new int[]{10, 1}, false, true));
        line(out, "placeOrder unknown customer", shop.placeOrder("C9", new String[]{"BOOK-1"}, new int[]{1}, false, false));
        line(out, "placeOrder out of stock", shop.placeOrder("C1", new String[]{"PHONE-1"}, new int[]{9}, false, false));
        line(out, "placeOrder empty", shop.placeOrder("C1", new String[0], new int[0], false, false));

        line(out, "pay " + o1, shop.pay(o1, "4111111111111111"));
        line(out, "pay " + o2, shop.pay(o2, "4222222222222222"));
        line(out, "pay " + o3 + " declined", shop.pay(o3, "4000000000000000"));
        line(out, "pay " + o2 + " again", shop.pay(o2, "4222222222222222"));
        line(out, "pay " + o4, shop.pay(o4, "4111111111111111"));

        line(out, "ship " + o1, shop.ship(o1));
        line(out, "ship " + o2, shop.ship(o2));
        line(out, "ship " + o3 + " unpaid", shop.ship(o3));
        line(out, "cancel " + o3, shop.cancel(o3, "4000000000000000"));
        line(out, "cancel " + o4 + " paid", shop.cancel(o4, "4111111111111111"));
        line(out, "cancel " + o1 + " shipped", shop.cancel(o1, "4111111111111111"));

        line(out, "return " + o2 + " day 3", String.valueOf(shop.returnItem(o2, "PHONE-1", 1, 3, "4222222222222222")));
        line(out, "return " + o1 + " day 20", String.valueOf(shop.returnItem(o1, "BOOK-1", 1, 20, "4111111111111111")));
        line(out, "return " + o1 + " day 31", String.valueOf(shop.returnItem(o1, "BOOK-1", 1, 31, "4111111111111111")));

        line(out, "invoice " + o1, shop.issueInvoice(o1));
        line(out, "invoice " + o2, shop.issueInvoice(o2));
        line(out, "invoice " + o3 + " cancelled", shop.issueInvoice(o3));

        line(out, "points C1", String.valueOf(shop.points("C1")));
        line(out, "points C2", String.valueOf(shop.points("C2")));

        section(out, "MAIL", globals.mail());
        section(out, "GATEWAY", globals.gateway());
        section(out, "AUDIT", globals.audit());
        section(out, "PRODUCTS", globals.rows("PRODUCTS"));
        section(out, "INVOICES", globals.rows("INVOICES"));
        out.append("== REPORT\n").append(shop.dailyReport());

        Approvals.verify("m7-s10-god-class.txt", out.toString());
    }

    /**
     * Łapie zmianę {@code double} na {@code BigDecimal} „przy okazji” wydzielania cennika. Dokładnie
     * 11 * 19.90 * 0.95 = 207.955, co z HALF_UP daje 207.96. W {@code double} wynik to 207.95499999999996,
     * więc start zwraca 207.95. Ta różnica należy do zachowania, dopóki właściciel reguły nie zdecyduje inaczej.
     */
    @Test
    @DisplayName("cennik liczy w double: 11 kabli dla firmy kosztuje 207.95, nie 207.96")
    void priceListKeepsDoubleArithmetic() {
        catalogAndCustomers();
        shop.placeOrder("C3", new String[]{"CABLE-1"}, new int[]{11}, false, false);
        assertEquals(List.of("order ZAM-1 207.95"), globals.audit());
    }

    /** Łapie „poprawkę przy okazji”: rabat od 10 sztuk w tym samym commicie co wydzielenie cennika. */
    @Test
    @DisplayName("rabat ilościowy dalej od 11 sztuk: 10 kabli bez rabatu, z dostawą = 213.99")
    void volumeDiscountThresholdUnchanged() {
        catalogAndCustomers();
        shop.placeOrder("C1", new String[]{"CABLE-1"}, new int[]{10}, false, false);
        assertEquals(List.of("order ZAM-1 213.99"), globals.audit());
    }

    /** Łapie przestawienie powiadomień przy wydzielaniu: najpierw stan magazynu, potem potwierdzenie. */
    @Test
    @DisplayName("kolejność poczty przy zamówieniu: niski stan, potem potwierdzenie dla klienta")
    void lowStockMailBeforeConfirmation() {
        catalogAndCustomers();
        shop.placeOrder("C1", new String[]{"MUG-1"}, new int[]{1}, false, false);
        assertEquals(List.of(
                "to=magazyn@shop.example | Niski stan | MUG-1 zostało 2",
                "to=anna@example.com | Zamowienie ZAM-1 | Dziekujemy Anna, do zaplaty 39.49 zl"), globals.mail());
    }

    /** Klasa pierwotna zostaje fasadą: klienci nie wymagają zmian (slajd 7.10, „Przepisanie a stopniowy podział”). */
    @Test
    @DisplayName("publiczny interfejs ShopManager bez zmian: te same metody i statyczny zegar")
    void publicApiUnchanged() throws ReflectiveOperationException {
        Class<?> type = shop.getClass();
        Set<String> publicMethods = Arrays.stream(type.getDeclaredMethods())
                .filter(method -> Modifier.isPublic(method.getModifiers()))
                .map(GodClassContractTest::signature)
                .collect(Collectors.toCollection(TreeSet::new));
        assertEquals(new TreeSet<>(List.of(
                "addProduct(String,String,double,int,int)",
                "cancel(String,String)",
                "dailyReport()",
                "issueInvoice(String)",
                "pay(String,String)",
                "placeOrder(String,String[],int[],boolean,boolean)",
                "points(String)",
                "registerCustomer(String,String,String,String,int,int)",
                "returnItem(String,String,int,int,String)",
                "ship(String)")), publicMethods);
        assertTrue(Modifier.isStatic(type.getField("clock").getModifiers()), "ShopManager.clock zostaje publicznym polem statycznym");
    }

    private static String signature(Method method) {
        return method.getName() + Arrays.stream(method.getParameterTypes())
                .map(Class::getSimpleName).collect(Collectors.joining(",", "(", ")"));
    }

    private static String line(StringBuilder out, String operation, String result) {
        out.append(operation).append(" -> ").append(result).append('\n');
        return result;
    }

    private static void section(StringBuilder out, String name, List<String> lines) {
        out.append("== ").append(name).append('\n');
        lines.forEach(entry -> out.append(entry).append('\n'));
    }
}
