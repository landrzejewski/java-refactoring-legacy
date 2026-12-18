package pl.training.workshop.m2.s04_test_pyramid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import pl.training.workshop.m2.s04_test_pyramid.step4.PriceCalculator;
import pl.training.workshop.m2.s04_test_pyramid.step4.ShopApp;

/**
 * Test komponentu (od kroku 4): {@code ShopApp} z prawdziwą regułą ceny i repozytorium w pamięci. Przejmuje
 * scenariusze parsowania i odpowiedzi z testów systemowych - szybciej i bez zależności od formatu pliku.
 */
@DisplayName("m2/s04 step4 - test komponentu ShopApp")
final class Step4ComponentTest {
    @TempDir
    Path dir;

    private final InMemoryOrderRepository orders = new InMemoryOrderRepository();

    private ShopEndpoint app() {
        return new ShopApp(new PriceCalculator(), orders, dir.resolve("mail.log"));
    }

    @Test
    @DisplayName("zamówienie trafia do repozytorium z kwotą z reguły ceny, kolejne dostaje ZAM-2")
    void ordersGetConsecutiveIds() {
        ShopEndpoint app = app();
        assertEquals("OK ZAM-1 114.98", app.handle("ORDER;jan@example.com;A-100x2,C-300x1"));
        assertEquals("OK ZAM-2 134.99", app.handle("ORDER;ewa@example.com;B-200x1"));
        assertEquals(List.of(new PlacedOrder("ZAM-1", "jan@example.com", new BigDecimal("114.98")),
                new PlacedOrder("ZAM-2", "ewa@example.com", new BigDecimal("134.99"))), orders.findAll());
    }

    @Test
    @DisplayName("nieznany towar: ERR, nic nie zapisano i nic nie wysłano")
    void unknownProductWritesNothing() {
        assertEquals("ERR unknown product Z-999", app().handle("ORDER;jan@example.com;A-100x1,Z-999x1"));
        assertEquals(List.of(), orders.findAll());
        assertFalse(Files.exists(dir.resolve("mail.log")));
    }

    @Test
    @DisplayName("nieznany towar zgłaszany przed odczytem liczby sztuk")
    void unknownProductCheckedBeforeQuantity() {
        assertEquals("ERR unknown product Z-999", app().handle("ORDER;jan@example.com;Z-999xabc"));
    }

    @Test
    @DisplayName("błędna liczba sztuk: NumberFormatException (stare zachowanie)")
    void malformedQuantityThrows() {
        assertThrows(NumberFormatException.class, () -> app().handle("ORDER;jan@example.com;A-100xabc"));
    }

    @Test
    @DisplayName("ERR bad request dla złej liczby pól i innej komendy")
    void badRequest() {
        assertEquals("ERR bad request", app().handle("ORDER;jan@example.com"));
        assertEquals("ERR bad request", app().handle("CANCEL;jan@example.com;A-100x1"));
    }

    @Test
    @DisplayName("treść wpisu w mail.log")
    void mailLogLine() throws IOException {
        app().handle("ORDER;jan@example.com;B-200x1");
        assertEquals(List.of("TO jan@example.com: Zamowienie ZAM-1 na kwote 134.99 zl"),
                Files.readAllLines(dir.resolve("mail.log")));
    }
}
