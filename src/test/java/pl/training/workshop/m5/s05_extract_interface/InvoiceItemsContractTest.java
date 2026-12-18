package pl.training.workshop.m5.s05_extract_interface;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Pozycje faktury z produktów i opłat za dostawę. Wspólne dla start i wszystkich kroków.
 *
 * <p>Pozycje dodaje się przez stare wejścia {@code addItem(Product)} i {@code addItem(DeliveryCharge)} - istnieją
 * w każdym wariancie. Od kroku 2 dochodzi wejście przez zmienną typu {@code Billable} (hook
 * {@link #addProductAsBillable}); test zgodności przeciążeń jest do tego czasu pomijany.
 */
abstract class InvoiceItemsContractTest {

    /** Hook wariantu: {@code new Invoice(number)}. */
    protected abstract InvoiceOperations newInvoice(String number);

    /** Hook wariantu: {@code ((Invoice) invoice).addItem(new Product(...))} - przeciążenie z typem {@code Product}. */
    protected abstract void addProduct(InvoiceOperations invoice, String sku, String name, BigDecimal net, VatRate rate);

    /** Hook wariantu: {@code ((Invoice) invoice).addItem(new DeliveryCharge(...))}. */
    protected abstract void addDelivery(InvoiceOperations invoice, String carrier, BigDecimal net);

    /** Hook wariantu: klasy {@code Invoice}, {@code Product}, {@code DeliveryCharge} - do sprawdzenia zgodności binarnej. */
    protected abstract Class<?> invoiceType();

    protected abstract Class<?> productType();

    protected abstract Class<?> deliveryChargeType();

    /**
     * Dodaje produkt przez zmienną typu {@code Billable}: {@code Billable item = new Product(...); invoice.addItem(item)}.
     * Zwraca false, gdy wariant nie ma jeszcze interfejsu roli (start, krok 1).
     */
    protected boolean addProductAsBillable(InvoiceOperations invoice, String sku, String name, BigDecimal net, VatRate rate) {
        return false;
    }

    @Nested
    @DisplayName("pozycje")
    class Lines {
        @Test
        @DisplayName("produkt: nazwa, netto, stawka i brutto zaokrąglone do grosza")
        void productLine() {
            InvoiceOperations invoice = newInvoice("FV/1");
            addProduct(invoice, "KB-01", "Klawiatura", new BigDecimal("199.99"), VatRate.STANDARD);
            assertEquals(List.of(new InvoiceLine("Klawiatura", new BigDecimal("199.99"), VatRate.STANDARD, new BigDecimal("245.99"))),
                    invoice.lines());
        }

        /** Połówka grosza w górę (HALF_UP): 0.50 * 1.05 = 0.525 -> 0.53. Łapie HALF_EVEN albo brak {@code setScale}. */
        @Test
        @DisplayName("połówka grosza zaokrąglana w górę")
        void halfCentRoundsUp() {
            InvoiceOperations invoice = newInvoice("FV/1");
            addProduct(invoice, "ZK-1", "Zakładka do książki", new BigDecimal("0.50"), VatRate.SUPER_REDUCED);
            assertEquals(new BigDecimal("0.53"), invoice.lines().getFirst().gross());
        }

        @Test
        @DisplayName("dostawa: nazwa z przewoźnikiem i stawka podstawowa")
        void deliveryLine() {
            InvoiceOperations invoice = newInvoice("FV/1");
            addDelivery(invoice, "InPost", new BigDecimal("12.19"));
            assertEquals(List.of(new InvoiceLine("Dostawa: InPost", new BigDecimal("12.19"), VatRate.STANDARD, new BigDecimal("14.99"))),
                    invoice.lines());
        }

        @Test
        @DisplayName("sumy faktury z produktami i dostawą")
        void mixedTotals() {
            InvoiceOperations invoice = newInvoice("FV/1");
            addProduct(invoice, "KB-01", "Klawiatura", new BigDecimal("199.99"), VatRate.STANDARD);
            addProduct(invoice, "BK-7", "Książka", new BigDecimal("39.90"), VatRate.SUPER_REDUCED);
            addDelivery(invoice, "InPost", new BigDecimal("12.19"));
            assertEquals(new BigDecimal("252.08"), invoice.totalNet());
            assertEquals(new BigDecimal("302.88"), invoice.totalGross());
        }
    }

    @Nested
    @DisplayName("zgodność wejść")
    class Compatibility {
        /**
         * Zgodność binarna: klient skompilowany ze starą wersją szuka metody o deskryptorze {@code addItem(Product)}.
         * Łapie zastąpienie starych metod jedną {@code addItem(Billable)} - kod źródłowy klientów nadal by się
         * skompilował, ale stary plik klasy dostałby {@code NoSuchMethodError}.
         */
        @Test
        @DisplayName("stare metody addItem(Product) i addItem(DeliveryCharge) nadal istnieją")
        void oldEntryPointsStillExist() {
            assertDoesNotThrow(() -> invoiceType().getMethod("addItem", productType()));
            assertDoesNotThrow(() -> invoiceType().getMethod("addItem", deliveryChargeType()));
        }

        /**
         * Dwa przeciążenia o spokrewnionych typach muszą działać tak samo. Łapie nową {@code addItem(Billable)},
         * która buduje pozycję inaczej niż stara (np. bez {@code setScale}), oraz starą metodę wołającą
         * {@code addItem(product)} bez rzutowania (rekurencja, {@code StackOverflowError}).
         */
        @Test
        @DisplayName("ten sam produkt przez addItem(Product) i przez zmienną Billable daje tę samą pozycję")
        void sameLineThroughBothOverloads() {
            InvoiceOperations viaRole = newInvoice("FV/2");
            assumeTrue(addProductAsBillable(viaRole, "KB-01", "Klawiatura", new BigDecimal("199.99"), VatRate.STANDARD),
                    "wariant nie ma jeszcze interfejsu Billable (krok 2)");
            InvoiceOperations viaProduct = newInvoice("FV/1");
            addProduct(viaProduct, "KB-01", "Klawiatura", new BigDecimal("199.99"), VatRate.STANDARD);
            assertEquals(viaProduct.lines(), viaRole.lines());
        }
    }
}
