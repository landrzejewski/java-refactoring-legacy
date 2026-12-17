package pl.training.exercises.m9.ex01_store_modules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Zachowanie sklepu. Te same testy uruchamia {@link StoreTest} na kodzie startowym i na rozwiązaniu.
 * Testy korzystają tylko z kontraktu: {@link StoreApi} i {@link OrderLine}.
 */
abstract class StoreContract {

    protected abstract StoreApi store();

    private StoreApi store;

    @BeforeEach
    void openStore() {
        store = store();
        store.addProduct("HERB-01", "Herbata zielona", new BigDecimal("24.50"), 10);
        store.addProduct("CZAJ-01", "Czajnik", new BigDecimal("89.00"), 3);
        store.addProduct("KUB-01", "Kubek", new BigDecimal("19.90"), 20);
    }

    private static OrderLine line(String sku, int quantity) {
        return new OrderLine(sku, quantity);
    }

    private String order(OrderLine... lines) {
        return store.placeOrder("Anna", List.of(lines));
    }

    @Test
    void wholeOrderAndInvoice() {
        assertEquals("Z1", order(line("HERB-01", 2), line("CZAJ-01", 1)));

        assertEquals("""
                FAKTURA FV/1 do zamowienia Z1
                Klient: Anna
                Herbata zielona x2 po 24.50 = 49.00
                Czajnik x1 po 89.00 = 89.00
                Dostawa: 0.00
                Brutto: 138.00, netto: 112.20, VAT: 25.80
                """, store.issueInvoice("Z1"));
    }

    @Test
    void orderTakesGoodsFromStock() {
        order(line("HERB-01", 2), line("CZAJ-01", 1));

        assertEquals(8, store.stock("HERB-01"));
        assertEquals(2, store.stock("CZAJ-01"));
        assertEquals(20, store.stock("KUB-01"));
    }

    @Test
    void unknownProductHasNoStock() {
        assertEquals(0, store.stock("NOPE"));
    }

    @Test
    void orderIdsAreSequentialAndRejectedOrdersDoNotUseThem() {
        assertEquals("ERROR: nieznany produkt NOPE", order(line("NOPE", 1)));
        assertEquals("Z1", order(line("KUB-01", 1)));
        assertEquals("Z2", order(line("KUB-01", 1)));
    }

    @ParameterizedTest(name = "cena {0} -> dostawa {1}, brutto {2}, netto {3}, VAT {4}")
    @CsvSource({
            "99.99,  12.00, 111.99, 91.05, 20.94",
            "100.00, 0.00,  100.00, 81.30, 18.70"})
    void freeShippingFromHundredInclusive(String price, String shipping, String gross, String net, String vat) {
        store.addProduct("ZEST-01", "Zestaw", new BigDecimal(price), 5);
        order(line("ZEST-01", 1));

        String invoice = store.issueInvoice("Z1");

        assertEquals("Dostawa: " + shipping, row(invoice, 3));
        assertEquals("Brutto: " + gross + ", netto: " + net + ", VAT: " + vat, row(invoice, 4));
    }

    @Test
    void shippingDependsOnValueOfAllGoods() {
        order(line("KUB-01", 3), line("HERB-01", 1));

        String invoice = store.issueInvoice("Z1");

        assertEquals("Kubek x3 po 19.90 = 59.70", row(invoice, 2));
        assertEquals("Herbata zielona x1 po 24.50 = 24.50", row(invoice, 3));
        assertEquals("Dostawa: 12.00", row(invoice, 4));
        assertEquals("Brutto: 96.20, netto: 78.21, VAT: 17.99", row(invoice, 5));
    }

    @Test
    void linesOfTheSameProductAreMerged() {
        order(line("HERB-01", 2), line("KUB-01", 1), line("HERB-01", 3));

        String invoice = store.issueInvoice("Z1");

        assertEquals("Herbata zielona x5 po 24.50 = 122.50", row(invoice, 2));
        assertEquals("Kubek x1 po 19.90 = 19.90", row(invoice, 3));
        assertEquals(5, store.stock("HERB-01"));
    }

    @Test
    void mergedQuantityIsCheckedAgainstStock() {
        assertEquals("ERROR: brak towaru CZAJ-01 (dostepne 3)", order(line("CZAJ-01", 2), line("CZAJ-01", 2)));
        assertEquals(3, store.stock("CZAJ-01"));
    }

    @Test
    void wholeStockCanBeSold() {
        assertEquals("Z1", order(line("CZAJ-01", 3)));
        assertEquals(0, store.stock("CZAJ-01"));
        assertEquals("ERROR: brak towaru CZAJ-01 (dostepne 0)", order(line("CZAJ-01", 1)));
    }

    @Test
    void rejectedOrderTakesNothingFromStock() {
        assertEquals("ERROR: nieznany produkt NOPE", order(line("HERB-01", 4), line("NOPE", 1)));
        assertEquals("ERROR: brak towaru CZAJ-01 (dostepne 3)", order(line("KUB-01", 2), line("CZAJ-01", 4)));

        assertEquals(10, store.stock("HERB-01"));
        assertEquals(20, store.stock("KUB-01"));
    }

    @Test
    void firstProblemInOrderOfLinesIsReported() {
        assertEquals("ERROR: brak towaru HERB-01 (dostepne 10)", order(line("HERB-01", 11), line("NOPE", 1)));
        assertEquals("ERROR: nieznany produkt NOPE", order(line("NOPE", 1), line("HERB-01", 11)));
    }

    @Test
    void emptyOrderIsRejected() {
        assertEquals("ERROR: puste zamowienie", store.placeOrder("Anna", List.of()));
    }

    @ParameterizedTest(name = "ilość {0}")
    @CsvSource({"0", "-1"})
    void quantityMustBePositive(int quantity) {
        assertEquals("ERROR: niepoprawna ilosc", order(line("HERB-01", 1), line("KUB-01", quantity)));
        assertEquals(10, store.stock("HERB-01"));
    }

    @Test
    void cancellingReturnsGoodsToStock() {
        order(line("HERB-01", 2), line("CZAJ-01", 3));

        assertEquals("ANULOWANO Z1", store.cancelOrder("Z1"));
        assertEquals(10, store.stock("HERB-01"));
        assertEquals(3, store.stock("CZAJ-01"));
    }

    @Test
    void orderCanBeCancelledOnlyOnce() {
        order(line("HERB-01", 2));
        store.cancelOrder("Z1");

        assertEquals("ERROR: zamowienie juz anulowane", store.cancelOrder("Z1"));
        assertEquals(10, store.stock("HERB-01"));
    }

    @Test
    void unknownOrderCannotBeCancelledOrInvoiced() {
        assertEquals("ERROR: nieznane zamowienie Z9", store.cancelOrder("Z9"));
        assertEquals("ERROR: nieznane zamowienie Z9", store.issueInvoice("Z9"));
    }

    @Test
    void invoicedOrderCannotBeCancelled() {
        order(line("HERB-01", 2));
        store.issueInvoice("Z1");

        assertEquals("ERROR: zamowienie zafakturowane", store.cancelOrder("Z1"));
        assertEquals(8, store.stock("HERB-01"));
    }

    @Test
    void cancelledOrderCannotBeInvoicedAndDoesNotUseInvoiceNumber() {
        order(line("HERB-01", 1));
        order(line("KUB-01", 1));
        store.cancelOrder("Z1");

        assertEquals("ERROR: zamowienie anulowane", store.issueInvoice("Z1"));
        assertEquals("FAKTURA FV/1 do zamowienia Z2", row(store.issueInvoice("Z2"), 0));
    }

    @Test
    void invoiceIsIssuedOnceAndNumberedInOrderOfIssuing() {
        order(line("HERB-01", 1));
        order(line("KUB-01", 1));

        String first = store.issueInvoice("Z2");

        assertEquals("FAKTURA FV/1 do zamowienia Z2", row(first, 0));
        assertEquals(first, store.issueInvoice("Z2"));
        assertEquals("FAKTURA FV/2 do zamowienia Z1", row(store.issueInvoice("Z1"), 0));
    }

    @Test
    void invoiceShowsCustomerOfTheOrder() {
        store.placeOrder("Hurtownia Mazur", List.of(line("KUB-01", 1)));

        assertEquals("Klient: Hurtownia Mazur", row(store.issueInvoice("Z1"), 1));
    }

    private static String row(String text, int index) {
        return text.split("\n")[index];
    }
}
