package pl.training.workshop.m2.s04_test_pyramid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pierwsza siatka bezpieczeństwa w kodzie legacy: scenariusze przez {@code handle(...)} i pliki.
 * Kod da się uruchomić tylko w całości, więc test jest szeroki (slajd 2.4, „Strategia testowania kodu legacy”).
 *
 * <p>Działa dla start, step1, step2 i step3. W kroku 4 reguły ceny sprawdzają testy jednostkowe, format
 * pliku test integracyjny, a parsowanie test komponentu - scenariusze systemowe są usuwane, zostaje
 * {@link ShopAppWiringTest}.
 */
abstract class ShopAppSystemTest extends ShopAppWiringTest {
    @Test
    @DisplayName("9 sztuk: bez rabatu (405.00)")
    void nineItemsNoDiscount() {
        assertEquals("OK ZAM-1 405.00", app().handle("ORDER;jan@example.com;A-100x9"));
    }

    @Test
    @DisplayName("10 sztuk: rabat 5% (427.50)")
    void tenItemsDiscount() {
        assertEquals("OK ZAM-1 427.50", app().handle("ORDER;jan@example.com;A-100x10"));
    }

    @Test
    @DisplayName("199.98: dostawa 14.99 doliczona (214.97)")
    void belowTwoHundredPaysShipping() {
        assertEquals("OK ZAM-1 214.97", app().handle("ORDER;jan@example.com;A-100x4,C-300x2"));
    }

    @Test
    @DisplayName("200.00: dostawa darmowa")
    void twoHundredShipsFree() {
        assertEquals("OK ZAM-1 200.00", app().handle("ORDER;jan@example.com;A-100x4,D-400x4"));
    }

    @Test
    @DisplayName("drugie zamówienie: ZAM-2, dopisane pod pierwszym, nagłówek raz")
    void secondOrderAppends() throws IOException {
        ShopEndpoint app = app();
        app.handle("ORDER;jan@example.com;B-200x1");
        assertEquals("OK ZAM-2 134.99", app.handle("ORDER;ewa@example.com;B-200x1"));
        assertEquals(List.of("id;email;total", "ZAM-1;jan@example.com;134.99", "ZAM-2;ewa@example.com;134.99"),
                ordersFile());
    }

    @Test
    @DisplayName("nieznany towar: ERR, nic nie zapisano i nic nie wysłano")
    void unknownProductWritesNothing() {
        assertEquals("ERR unknown product Z-999", app().handle("ORDER;jan@example.com;A-100x1,Z-999x1"));
        assertFalse(Files.exists(dataDir.resolve("orders.csv")));
        assertFalse(Files.exists(dataDir.resolve("mail.log")));
    }

    /** Łapie rozdzielenie pętli na „najpierw parsuj liczby, potem sprawdzaj towary”. */
    @Test
    @DisplayName("nieznany towar zgłaszany przed odczytem liczby sztuk (Z-999xabc -> ERR, nie wyjątek)")
    void unknownProductCheckedBeforeQuantity() {
        assertEquals("ERR unknown product Z-999", app().handle("ORDER;jan@example.com;Z-999xabc"));
    }

    @Test
    @DisplayName("błędna liczba sztuk znanego towaru: NumberFormatException wychodzi z handle (stare zachowanie)")
    void malformedQuantityThrows() {
        assertThrows(NumberFormatException.class, () -> app().handle("ORDER;jan@example.com;A-100xabc"));
    }

    @Test
    @DisplayName("żądanie bez trzech pól albo bez ORDER: ERR bad request")
    void badRequest() {
        assertEquals("ERR bad request", app().handle("ORDER;jan@example.com"));
        assertEquals("ERR bad request", app().handle("CANCEL;jan@example.com;A-100x1"));
    }
}
