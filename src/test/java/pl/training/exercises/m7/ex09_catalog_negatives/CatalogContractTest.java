package pl.training.exercises.m7.ex09_catalog_negatives;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Zachowanie katalogu, wspólne dla start i solution. Usunięcie zaprzeczeń nie może zmienić żadnej odpowiedzi. */
abstract class CatalogContractTest {
    protected abstract CatalogOperations newCatalog();

    private CatalogOperations catalog;

    @BeforeEach
    void catalogWithProducts() {
        catalog = newCatalog();
        catalog.addProduct("BOOK-1", new BigDecimal("89.00"), 20, false);
        catalog.addProduct("MUG-1", new BigDecimal("24.50"), 1, false);
        catalog.addProduct("PHONE-1", new BigDecimal("1299.99"), 0, true);
        catalog.addProduct("CABLE-1", new BigDecimal("19.90"), -1, false); // błąd inwentaryzacji
    }

    /** Łapie {@code isAvailable() { return stock >= 0; }}: produkt z zerowym stanem stałby się dostępny. */
    @Test
    @DisplayName("granica dostępności: 1 sztuka dostępna, 0 sztuk niedostępne")
    void availabilityBoundary() {
        assertTrue(catalog.canAddToCart("MUG-1"));
        assertFalse(catalog.canAddToCart("PHONE-1"));
    }

    @Test
    @DisplayName("ujemny stan (błąd inwentaryzacji) też oznacza niedostępny")
    void negativeStockIsUnavailable() {
        assertFalse(catalog.canAddToCart("CABLE-1"));
    }

    @Test
    @DisplayName("lista braków zawiera produkty z zerowym i ujemnym stanem, w kolejności dodania")
    void outOfStockList() {
        assertEquals(List.of("PHONE-1", "CABLE-1"), catalog.outOfStock());
    }

    @Test
    @DisplayName("rabat 10% obniża cenę produktu objętego rabatami")
    void discountApplies() {
        assertEquals(new BigDecimal("80.10"), catalog.price("BOOK-1", 10));
    }

    /** Łapie zmianę nazwy pola {@code notDiscountable} na {@code discountable} bez odwrócenia wartości. */
    @Test
    @DisplayName("produkt wyłączony z rabatów płaci cenę katalogową")
    void notDiscountableKeepsPrice() {
        assertEquals(new BigDecimal("1299.99"), catalog.price("PHONE-1", 10));
    }

    @Test
    @DisplayName("klient z nieopłaconą fakturą nie złoży zamówienia, z opłaconą i bez faktur - tak")
    void unpaidInvoiceBlocksOrder() {
        catalog.addInvoice("C1", "FV/2026/0001", false);
        catalog.addInvoice("C2", "FV/2026/0002", true);
        assertFalse(catalog.canPlaceOrder("C1"));
        assertTrue(catalog.canPlaceOrder("C2"));
        assertTrue(catalog.canPlaceOrder("C3"));
    }

    /** Łapie zmianę klucza na {@code "discountable"} albo wypisanie nieodwróconej wartości pola. */
    @Test
    @DisplayName("JSON dla porównywarki zachowuje klucz notDiscountable w starym znaczeniu")
    void jsonFormatUnchanged() {
        assertEquals("{\"sku\":\"PHONE-1\",\"price\":1299.99,\"stock\":0,\"notDiscountable\":true}",
                catalog.productJson("PHONE-1"));
        assertEquals("{\"sku\":\"BOOK-1\",\"price\":89.00,\"stock\":20,\"notDiscountable\":false}",
                catalog.productJson("BOOK-1"));
    }
}
