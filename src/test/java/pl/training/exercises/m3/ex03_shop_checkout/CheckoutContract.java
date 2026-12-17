package pl.training.exercises.m3.ex03_shop_checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Zachowanie zamówienia w sklepie. Te same testy uruchamia {@link CheckoutTest} na kodzie startowym i na rozwiązaniu.
 * Testy korzystają tylko z kontraktu: {@link CheckoutEndpoint}, {@link Database}, {@link MailServer}
 * oraz korzenia kompozycji {@code ShopApplication.checkout(Database, MailServer)}.
 */
abstract class CheckoutContract {

    private static final String EMAIL = "anna@example.com";

    private final Database database = new Database();
    private final MailServer mailServer = new MailServer();

    protected abstract CheckoutEndpoint checkout(Database database, MailServer mailServer);

    @BeforeEach
    void products() {
        product("K-01", "Kubek", "29.90");
        product("P-02", "Plakat", "49.90");
        product("L-03", "Lampa", "299.99");
        product("F-04", "Fotel", "300.00");
        product("G-05", "Gumka", "0.05");
        product("T-06", "Torba", "150.00");
        product("S-07", "Szalik", "149.99");
    }

    private void product(String sku, String name, String price) {
        database.insert("products", sku, name, new BigDecimal(price));
    }

    private String order(String items) {
        return checkout(database, mailServer).handle(Map.of("email", EMAIL, "items", items));
    }

    private List<List<String>> orderRows() {
        return database.selectAll("orders").stream()
                .map(row -> Arrays.stream(row).map(String::valueOf).toList())
                .toList();
    }

    @Test
    void wholeOrder() {
        String response = order("K-01:2,P-02:1");

        assertEquals("201 ZAM-1 124.69", response);
        assertEquals(List.of(List.of("ZAM-1", EMAIL, "3", "124.69")), orderRows());
        assertEquals(List.of(new MailServer.Mail("sklep@example.com", EMAIL, "Potwierdzenie zamowienia ZAM-1", """
                Dziekujemy za zamowienie ZAM-1
                Kubek x2 59.80
                Plakat x1 49.90
                Wartosc: 109.70
                Rabat: 0.00
                Dostawa: 14.99
                Do zaplaty: 124.69
                """)), mailServer.sent());
    }

    @Test
    void ordersAreNumberedConsecutively() {
        assertEquals("201 ZAM-1 44.89", order("K-01:1"));
        assertEquals("201 ZAM-2 64.89", order("P-02:1"));

        assertEquals(2, orderRows().size());
        assertEquals("Potwierdzenie zamowienia ZAM-2", mailServer.sent().get(1).subject());
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(delimiter = '|', value = {
            "L-03:1       | 201 ZAM-1 299.99",
            "F-04:1       | 201 ZAM-1 270.00",
            "F-04:1,G-05:1| 201 ZAM-1 270.04",
            "T-06:1       | 201 ZAM-1 150.00",
            "S-07:1       | 201 ZAM-1 164.98",
            "G-05:3       | 201 ZAM-1 15.14"})
    void discountFromThreeHundredAndFreeShippingFromOneHundredFifty(String items, String expectedResponse) {
        assertEquals(expectedResponse, order(items));
    }

    @Test
    void confirmationShowsDiscountRoundedHalfUpAndFreeShipping() {
        order("F-04:1,G-05:1");

        String body = mailServer.sent().getFirst().body();
        assertTrue(body.contains("Wartosc: 300.05\nRabat: 30.01\nDostawa: 0.00\nDo zaplaty: 270.04\n"), body);
    }

    @Test
    void itemsAndQuantitiesAreTrimmed() {
        assertEquals("201 ZAM-1 124.69", order(" K-01 : 2 , P-02:1"));
    }

    @Test
    void sameProductTwiceIsCountedTwice() {
        assertEquals("201 ZAM-1 104.69", order("K-01:2,K-01:1"));
        assertEquals("3", orderRows().getFirst().get(2));
    }

    @ParameterizedTest(name = "email={0}, items={1} -> {2}")
    @CsvSource(delimiter = '|', value = {
            "anna.example.com | K-01:1          | 400 Niepoprawny email",
            "anna@example.com | ' '             | 400 Pusty koszyk",
            "anna@example.com | K-01:0          | 400 Niepoprawna ilosc: 0",
            "anna@example.com | K-01:-2         | 400 Niepoprawna ilosc: -2",
            "anna@example.com | K-01:abc        | 400 Niepoprawna ilosc: abc",
            "anna@example.com | K-01:1,X-99:1   | 404 Brak produktu X-99",
            "anna@example.com | X-99:1,K-01:0   | 400 Niepoprawna ilosc: 0"})
    void rejectedOrderIsNeitherSavedNorConfirmed(String email, String items, String expectedResponse) {
        String response = checkout(database, mailServer).handle(Map.of("email", email, "items", items));

        assertEquals(expectedResponse, response);
        assertEquals(List.of(), orderRows());
        assertEquals(List.of(), mailServer.sent());
    }

    @Test
    void missingParametersAreRejected() {
        CheckoutEndpoint endpoint = checkout(database, mailServer);

        assertEquals("400 Niepoprawny email", endpoint.handle(Map.of("items", "K-01:1")));
        assertEquals("400 Pusty koszyk", endpoint.handle(Map.of("email", EMAIL)));
        assertEquals(List.of(), orderRows());
        assertEquals(List.of(), mailServer.sent());
    }
}
