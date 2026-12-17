package pl.training.exercises.m9.ex02_order_aggregate;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Zachowanie zamówień hurtowych widziane z zewnątrz. Te same testy uruchamia {@link PurchaseOrderTest}
 * na kodzie startowym i na rozwiązaniu. Testy korzystają tylko z kontraktu {@link OrderDesk}.
 */
abstract class PurchaseOrderContract {

    protected abstract OrderDesk desk();

    private OrderDesk desk;
    private String order;

    @BeforeEach
    void openOrder() {
        desk = desk();
        order = desk.open("Biuro Kowalski");
    }

    private String add(String sku, int quantity, String unitPrice) {
        return desk.addItem(order, sku, quantity, new BigDecimal(unitPrice));
    }

    @Test
    void wholeOrder() {
        assertEquals("PO-1", order);
        assertEquals("OK", add("PAPIER-A4", 10, "21.90"));
        assertEquals("OK", add("TONER", 1, "349.00"));

        assertEquals("PO-1 Biuro Kowalski SZKIC: PAPIER-A4 x10 po 21.90, TONER x1 po 349.00; razem 568.00",
                desk.summary(order));
        assertEquals("ZATWIERDZONO PO-1 razem 568.00", desk.confirm(order));
        assertEquals("PO-1 Biuro Kowalski ZATWIERDZONE: PAPIER-A4 x10 po 21.90, TONER x1 po 349.00; razem 568.00",
                desk.summary(order));
    }

    @Test
    void newOrderIsAnEmptyDraft() {
        assertEquals("PO-1 Biuro Kowalski SZKIC: brak pozycji; razem 0.00", desk.summary(order));
    }

    @Test
    void ordersAreNumberedAndIndependent() {
        String second = desk.open("Szkola nr 3");
        desk.addItem(second, "KREDA", 50, new BigDecimal("1.20"));

        assertEquals("PO-2", second);
        assertEquals("PO-2 Szkola nr 3 SZKIC: KREDA x50 po 1.20; razem 60.00", desk.summary(second));
        assertEquals("PO-1 Biuro Kowalski SZKIC: brak pozycji; razem 0.00", desk.summary(order));
    }

    @Test
    void addingTheSameProductIncreasesQuantity() {
        add("PAPIER-A4", 10, "21.90");
        add("TONER", 1, "349.00");

        assertEquals("OK", add("PAPIER-A4", 5, "21.9"));
        assertEquals("PO-1 Biuro Kowalski SZKIC: PAPIER-A4 x15 po 21.90, TONER x1 po 349.00; razem 677.50",
                desk.summary(order));
    }

    @Test
    void theSameProductCannotHaveTwoPrices() {
        add("PAPIER-A4", 10, "21.90");

        assertEquals("ERROR: inna cena dla PAPIER-A4", add("PAPIER-A4", 5, "19.90"));
        assertEquals("PO-1 Biuro Kowalski SZKIC: PAPIER-A4 x10 po 21.90; razem 219.00", desk.summary(order));
    }

    @ParameterizedTest(name = "ilość {0} -> {1}")
    @CsvSource({
            "-5,  ERROR: ilosc poza zakresem",
            "0,   ERROR: ilosc poza zakresem",
            "1,   OK",
            "100, OK",
            "101, ERROR: ilosc poza zakresem"})
    void quantityMustBeBetweenOneAndHundred(int quantity, String expected) {
        assertEquals(expected, add("TECZKA", quantity, "3.50"));
    }

    @ParameterizedTest(name = "dodane {0} do 60 -> {1}")
    @CsvSource({
            "40, OK",
            "41, ERROR: ilosc poza zakresem"})
    void mergedQuantityIsLimitedToHundred(int added, String expected) {
        add("TECZKA", 60, "3.50");

        assertEquals(expected, add("TECZKA", added, "3.50"));
    }

    @ParameterizedTest(name = "cena {0}")
    @CsvSource({"0.00", "-1.00"})
    void priceMustBePositive(String price) {
        assertEquals("ERROR: cena musi byc dodatnia", add("TECZKA", 1, price));
        assertEquals("PO-1 Biuro Kowalski SZKIC: brak pozycji; razem 0.00", desk.summary(order));
    }

    @Test
    void atMostFiveLines() {
        for (int i = 1; i <= 5; i++) {
            assertEquals("OK", add("P" + i, 1, "10.00"));
        }

        assertEquals("ERROR: limit 5 pozycji", add("P6", 1, "10.00"));
        assertEquals("OK", add("P1", 1, "10.00"));
        assertEquals("PO-1 Biuro Kowalski SZKIC: P1 x2 po 10.00, P2 x1 po 10.00, P3 x1 po 10.00, P4 x1 po 10.00, "
                + "P5 x1 po 10.00; razem 60.00", desk.summary(order));
    }

    @Test
    void removedLineFreesPlaceAndNewLineGoesToTheEnd() {
        for (int i = 1; i <= 5; i++) {
            add("P" + i, 1, "10.00");
        }

        assertEquals("OK", desk.removeItem(order, "P2"));
        assertEquals("OK", add("P6", 2, "5.00"));
        assertEquals("PO-1 Biuro Kowalski SZKIC: P1 x1 po 10.00, P3 x1 po 10.00, P4 x1 po 10.00, P5 x1 po 10.00, "
                + "P6 x2 po 5.00; razem 50.00", desk.summary(order));
    }

    @Test
    void changingQuantityRecalculatesTotal() {
        add("PAPIER-A4", 10, "21.90");
        add("DLUGOPIS", 3, "0.99");

        assertEquals("OK", desk.changeQuantity(order, "PAPIER-A4", 2));
        assertEquals("OK", desk.changeQuantity(order, "DLUGOPIS", 7));
        assertEquals("PO-1 Biuro Kowalski SZKIC: PAPIER-A4 x2 po 21.90, DLUGOPIS x7 po 0.99; razem 50.73",
                desk.summary(order));
    }

    @ParameterizedTest(name = "nowa ilość {0}")
    @CsvSource({"0", "101"})
    void changedQuantityMustBeInRange(int quantity) {
        add("PAPIER-A4", 10, "21.90");

        assertEquals("ERROR: ilosc poza zakresem", desk.changeQuantity(order, "PAPIER-A4", quantity));
        assertEquals("PO-1 Biuro Kowalski SZKIC: PAPIER-A4 x10 po 21.90; razem 219.00", desk.summary(order));
    }

    @Test
    void removingLineRecalculatesTotal() {
        add("PAPIER-A4", 10, "21.90");
        add("TONER", 1, "349.00");

        assertEquals("OK", desk.removeItem(order, "PAPIER-A4"));
        assertEquals("PO-1 Biuro Kowalski SZKIC: TONER x1 po 349.00; razem 349.00", desk.summary(order));
    }

    @Test
    void onlyExistingLinesCanBeChangedOrRemoved() {
        add("PAPIER-A4", 10, "21.90");

        assertEquals("ERROR: brak pozycji TONER", desk.changeQuantity(order, "TONER", 2));
        assertEquals("ERROR: brak pozycji TONER", desk.removeItem(order, "TONER"));
    }

    @Test
    void emptyOrderCannotBeConfirmed() {
        assertEquals("ERROR: puste zamowienie", desk.confirm(order));
    }

    @ParameterizedTest(name = "suma {0} -> {1}")
    @CsvSource({
            "49.99, ERROR: minimalna wartosc 50.00",
            "50.00, ZATWIERDZONO PO-1 razem 50.00"})
    void minimumValueIsFiftyInclusive(String price, String expected) {
        add("SEGREGATOR", 1, price);

        assertEquals(expected, desk.confirm(order));
    }

    @Test
    void confirmedOrderCannotBeChanged() {
        add("PAPIER-A4", 10, "21.90");
        desk.confirm(order);

        assertEquals("ERROR: zamowienie zatwierdzone", add("TONER", 1, "349.00"));
        assertEquals("ERROR: zamowienie zatwierdzone", add("PAPIER-A4", 1, "21.90"));
        assertEquals("ERROR: zamowienie zatwierdzone", desk.changeQuantity(order, "PAPIER-A4", 1));
        assertEquals("ERROR: zamowienie zatwierdzone", desk.removeItem(order, "PAPIER-A4"));
        assertEquals("ERROR: zamowienie zatwierdzone", desk.confirm(order));
        assertEquals("PO-1 Biuro Kowalski ZATWIERDZONE: PAPIER-A4 x10 po 21.90; razem 219.00", desk.summary(order));
    }

    @Test
    void rejectedConfirmationLeavesDraftOpen() {
        add("SEGREGATOR", 1, "12.00");
        desk.confirm(order);

        assertEquals("OK", desk.changeQuantity(order, "SEGREGATOR", 5));
        assertEquals("ZATWIERDZONO PO-1 razem 60.00", desk.confirm(order));
    }

    @Test
    void unknownOrderIsReported() {
        String expected = "ERROR: nieznane zamowienie PO-9";

        assertEquals(expected, desk.addItem("PO-9", "TONER", 1, new BigDecimal("349.00")));
        assertEquals(expected, desk.changeQuantity("PO-9", "TONER", 1));
        assertEquals(expected, desk.removeItem("PO-9", "TONER"));
        assertEquals(expected, desk.confirm("PO-9"));
        assertEquals(expected, desk.summary("PO-9"));
    }
}
