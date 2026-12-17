package pl.training.exercises.m4.ex01_invoice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import pl.training.exercises.m4.ex01_invoice.InvoiceData.Item;

/**
 * Zachowanie drukarki faktur. Te same testy uruchamia {@link InvoiceTest} na kodzie startowym i na rozwiązaniu.
 * Testy korzystają tylko z kontraktu: {@link InvoiceFormatter} i {@link InvoiceData}.
 */
abstract class InvoiceContract {

    private static final LocalDate ISSUED = LocalDate.of(2026, 3, 2);

    protected abstract InvoiceFormatter formatter();

    private String print(Item... items) {
        return formatter().format(new InvoiceData("FV/2026/03/017", "Hurtownia Mazur", ISSUED, List.of(items)));
    }

    private static Item item(String name, int quantity, String unitPrice, String category) {
        return new Item(name, quantity, new BigDecimal(unitPrice), category);
    }

    @Test
    void wholeInvoice() {
        assertEquals("""
                FAKTURA FV/2026/03/017
                Nabywca: Hurtownia Mazur
                Data wystawienia: 2026-03-02, termin platnosci: 2026-03-16
                1. Kawa ziarnista x4 netto 199.60 VAT 8% 15.97 brutto 215.57
                2. Poradnik x2 netto 178.00 VAT 5% 8.90 brutto 186.90
                3. Monitor x1 netto 1299.00 VAT 23% 298.77 brutto 1597.77
                Razem netto: 1676.60, VAT: 323.64, brutto: 2000.24
                Rabat 3%: 60.01
                Do zaplaty: 1940.23
                """, print(
                item("Kawa ziarnista", 4, "49.90", "FOOD"),
                item("Poradnik", 2, "89.00", "BOOK"),
                item("Monitor", 1, "1299.00", "ELECTRONICS")));
    }

    @ParameterizedTest(name = "kategoria {0} -> {1}")
    @CsvSource({
            "FOOD,        1. Towar x2 netto 100.00 VAT 8% 8.00 brutto 108.00",
            "BOOK,        1. Towar x2 netto 100.00 VAT 5% 5.00 brutto 105.00",
            "ELECTRONICS, 1. Towar x2 netto 100.00 VAT 23% 23.00 brutto 123.00",
            "OTHER,       1. Towar x2 netto 100.00 VAT 23% 23.00 brutto 123.00"})
    void vatRateDependsOnCategory(String category, String expectedLine) {
        assertEquals(expectedLine, line(print(item("Towar", 2, "50.00", category)), 3));
    }

    @Test
    void vatIsRoundedHalfUpForEachItemSeparately() {
        String invoice = print(item("Zakladka", 1, "2.50", "BOOK"), item("Zakladka", 1, "2.50", "BOOK"));

        assertEquals("1. Zakladka x1 netto 2.50 VAT 5% 0.13 brutto 2.63", line(invoice, 3));
        assertEquals("Razem netto: 5.00, VAT: 0.26, brutto: 5.26", line(invoice, 5));
    }

    @Test
    void noDiscountBelowThousandNet() {
        String invoice = print(item("Krzeslo", 1, "999.99", "FURNITURE"));

        assertFalse(invoice.contains("Rabat"));
        assertTrue(invoice.endsWith("Razem netto: 999.99, VAT: 230.00, brutto: 1229.99\nDo zaplaty: 1229.99\n"));
    }

    @Test
    void discountFromThousandNetInclusive() {
        String invoice = print(item("Biurko", 1, "1000.00", "FURNITURE"));

        assertTrue(invoice.endsWith("brutto: 1230.00\nRabat 3%: 36.90\nDo zaplaty: 1193.10\n"));
    }

    @ParameterizedTest(name = "netto {0} -> brutto {1}, termin {2}")
    @CsvSource({
            "4065.04, 5000.00, 2026-03-16",
            "4065.05, 5000.01, 2026-04-01"})
    void longerPaymentTermOnlyAboveFiveThousandGross(String net, String gross, String deadline) {
        String invoice = print(item("Serwer", 1, net, "ELECTRONICS"));

        assertEquals("Data wystawienia: 2026-03-02, termin platnosci: " + deadline, line(invoice, 2));
        assertTrue(invoice.contains("brutto: " + gross + "\n"));
    }

    @Test
    void itemsAreNumberedInOrder() {
        String invoice = print(item("A", 1, "1.00", "FOOD"), item("B", 1, "1.00", "FOOD"), item("C", 1, "1.00", "FOOD"));

        assertTrue(line(invoice, 3).startsWith("1. A"));
        assertTrue(line(invoice, 4).startsWith("2. B"));
        assertTrue(line(invoice, 5).startsWith("3. C"));
    }

    private static String line(String invoice, int index) {
        return invoice.split("\n")[index];
    }
}
