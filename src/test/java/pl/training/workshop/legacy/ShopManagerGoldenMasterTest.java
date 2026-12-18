package pl.training.workshop.legacy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Arrays;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Approvals;

/**
 * Golden master całego ShopLegacy (slajd 2.7). Jeden dzień sklepu z ustalonymi danymi i zegarem,
 * a potem wszystko, co da się zaobserwować: wyniki operacji, poczta, bramka, tabele i raport.
 * Zatwierdzony wynik: {@code src/test/resources/approved/shop-manager.txt}.
 */
final class ShopManagerGoldenMasterTest {
    private final StringBuilder out = new StringBuilder();

    @BeforeEach
    void freshSystem() {
        LegacyDb.reset();
        LegacyMailer.reset();
        LegacyPaymentGateway.reset();
        ShopManager.clock = Clock.fixed(Instant.parse("2026-03-14T10:15:00Z"), ZoneId.of("Europe/Warsaw"));
    }

    @AfterEach
    void restoreClock() {
        ShopManager.clock = Clock.systemDefaultZone();
    }

    @Test
    @DisplayName("jeden dzień sklepu daje zatwierdzony wynik")
    void oneDayOfShopProducesApprovedOutput() {
        var shop = new ShopManager();
        shop.addProduct("BOOK-1", "Refaktoryzacja", 89.00, 2, 20);
        shop.addProduct("PHONE-1", "Telefon", 1299.99, 1, 4);
        shop.addProduct("CABLE-1", "Kabel USB", 19.90, 0, 50);
        shop.addProduct("MUG-1", "Kubek", 24.50, 0, 3);
        shop.registerCustomer("C1", "Anna", "anna@example.com", "600100200", 0, 2);
        shop.registerCustomer("C2", "Bartek", "bartek@example.com", "", 1, 12);
        shop.registerCustomer("C3", "Firma Sp. z o.o.", "biuro@firma.example", null, 2, 0);

        String o1 = log("placeOrder C1 book x1", shop.placeOrder("C1", new String[]{"BOOK-1"}, new int[]{1}, false, false));
        String o2 = log("placeOrder C2 phone x1 express", shop.placeOrder("C2", new String[]{"PHONE-1"}, new int[]{1}, true, false));
        String o3 = log("placeOrder C3 cable x11", shop.placeOrder("C3", new String[]{"CABLE-1"}, new int[]{11}, false, false));
        String o4 = log("placeOrder C1 cable x10 + mug x1 gift",
                shop.placeOrder("C1", new String[]{"CABLE-1", "MUG-1"}, new int[]{10, 1}, false, true));
        log("placeOrder unknown customer", shop.placeOrder("C9", new String[]{"BOOK-1"}, new int[]{1}, false, false));
        log("placeOrder out of stock", shop.placeOrder("C1", new String[]{"PHONE-1"}, new int[]{9}, false, false));
        log("placeOrder empty", shop.placeOrder("C1", new String[0], new int[0], false, false));

        log("pay " + o1, shop.pay(o1, "4111111111111111"));
        log("pay " + o2, shop.pay(o2, "4222222222222222"));
        log("pay " + o3 + " declined", shop.pay(o3, "4000000000000000"));
        log("pay " + o2 + " again", shop.pay(o2, "4222222222222222"));
        log("pay " + o4, shop.pay(o4, "4111111111111111"));

        log("ship " + o1, shop.ship(o1));
        log("ship " + o2, shop.ship(o2));
        log("ship " + o3 + " unpaid", shop.ship(o3));
        log("cancel " + o3, shop.cancel(o3, "4000000000000000"));
        log("cancel " + o4 + " paid", shop.cancel(o4, "4111111111111111"));
        log("cancel " + o1 + " shipped", shop.cancel(o1, "4111111111111111"));

        log("return " + o2 + " day 3", String.valueOf(shop.returnItem(o2, "PHONE-1", 1, 3, "4222222222222222")));
        log("return " + o1 + " day 20", String.valueOf(shop.returnItem(o1, "BOOK-1", 1, 20, "4111111111111111")));
        log("return " + o1 + " day 31", String.valueOf(shop.returnItem(o1, "BOOK-1", 1, 31, "4111111111111111")));

        log("invoice " + o1, shop.issueInvoice(o1));
        log("invoice " + o2, shop.issueInvoice(o2));
        log("invoice " + o3 + " cancelled", shop.issueInvoice(o3));

        log("points C1", String.valueOf(shop.points("C1")));
        log("points C2", String.valueOf(shop.points("C2")));

        section("MAIL", LegacyMailer.SENT);
        section("GATEWAY", LegacyPaymentGateway.LOG);
        section("AUDIT", LegacyDb.AUDIT);
        section("PRODUCTS", LegacyDb.PRODUCTS.values().stream().map(Arrays::toString).toList());
        section("INVOICES", LegacyDb.INVOICES.values().stream().map(Arrays::toString).toList());
        out.append("== REPORT\n").append(shop.dailyReport());

        Approvals.verify("shop-manager.txt", out.toString());
    }

    private String log(String operation, String result) {
        out.append(operation).append(" -> ").append(result).append('\n');
        return result;
    }

    private void section(String name, Iterable<String> lines) {
        out.append("== ").append(name).append('\n');
        lines.forEach(line -> out.append(line).append('\n'));
    }
}
