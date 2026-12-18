package pl.training.workshop.m9.s04_layers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m9.s04_layers.step4.orders.domain.Order;
import pl.training.workshop.m9.s04_layers.step4.orders.domain.OrderLine;
import pl.training.workshop.m9.s04_layers.step4.orders.domain.OrderRejected;

@DisplayName("m9/s04 step4")
final class Step4Test extends LayersContractTest {
    @Override
    protected OrderApi newApp() {
        return new pl.training.workshop.m9.s04_layers.step4.OrderApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s04_layers.step4";
    }

    @Test
    @DisplayName("dziedzina testowana bez infrastruktury: rabat od 500,00 zł")
    void domainRulesWithoutInfrastructure() {
        Order order = Order.place("ZAM-7", "C1", List.of(new OrderLine("P1", 1, new BigDecimal("500.00"))));

        assertEquals(new BigDecimal("475.00"), order.total());
    }

    @Test
    @DisplayName("dziedzina testowana bez infrastruktury: odrzucenie z powodem")
    void domainRejectsWithoutInfrastructure() {
        var error = assertThrows(OrderRejected.class,
                () -> Order.place("ZAM-7", "C1", List.of(new OrderLine("P1", 51, BigDecimal.ONE))));

        assertEquals("invalid quantity P1", error.getMessage());
    }

    // --- tylko krok 4: nowy kanał CSV (nowa funkcja, nie refaktoryzacja) ---

    private CsvImport csv(OrderApi app) {
        return (CsvImport) app;
    }

    @Test
    @DisplayName("CSV: poprawne wiersze tworzą zamówienia jak HTTP")
    void csvCreatesOrders() {
        OrderApi app = newApp();

        List<String> results = csv(app).importCsv("C1,P1:2:19.99;P2:1:5.00\nC2,P1:1:500.00\n");

        assertEquals(List.of("created ZAM-1 total=44.98", "created ZAM-2 total=475.00"), results);
        assertEquals(List.of("ZAM-1;C1;44.98", "ZAM-2;C2;475.00"), app.storedOrders());
    }

    /** Łapie naiwny ruch: skopiowanie części reguł do importu zamiast wywołania przypadku użycia. */
    @Test
    @DisplayName("CSV wymusza te same reguły i komunikaty co HTTP")
    void csvEnforcesSameRulesAsHttp() {
        List<String[]> cases = List.of(
                new String[]{"C1", lines(11, "P1:1:1.00")},
                new String[]{"C1", "P1:51:1.00"},
                new String[]{"C1", "P1:0:1.00"},
                new String[]{"", "P1:1:1.00"},
                new String[]{"C1", ""},
                new String[]{"C1", "P1:x:1.00"});
        for (String[] c : cases) {
            String http = newApp().post(form(c[0], c[1])).body();
            List<String> imported = csv(newApp()).importCsv(c[0] + "," + c[1]);
            assertEquals(List.of("rejected: " + http), imported, "wiersz " + c[0] + "," + c[1]);
        }
    }

    @Test
    @DisplayName("CSV: odrzucony wiersz nie zatrzymuje importu pozostałych")
    void csvRejectedRowDoesNotStopImport() {
        OrderApi app = newApp();

        List<String> results = csv(app).importCsv("C1,P1:0:1.00\nC2,P1:1:9.99");

        assertEquals(List.of("rejected: invalid quantity P1", "created ZAM-1 total=9.99"), results);
    }
}
