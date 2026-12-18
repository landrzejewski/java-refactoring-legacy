package pl.training.workshop.m9.s05_bounded_context;

import java.math.BigDecimal;
import java.util.List;

/**
 * Kontrakt sceny: operacje sklepu, przez które testy rozmawiają z każdym wariantem (start, step1...).
 * Punkt wejścia wariantu to {@code ShopApp} z konstruktorem bezparametrowym - nie zmieniaj go.
 *
 * <p>{@link #addProduct} to formularz administratora: przyjmuje dane wszystkich działów naraz. Po refaktoryzacji
 * {@code ShopApp} rozdziela je między konteksty (katalog, magazyn, księgowość), ale sygnatura zostaje.
 */
public interface ShopOperations {
    void addProduct(String sku, String name, String category, BigDecimal listPrice,
                    int weightGrams, String location, String revenueAccount);

    /** Karta produktu w sklepie (kontekst katalogu). */
    String productPage(String sku);

    /** Etykieta kompletacji w magazynie (kontekst magazynu). */
    String pickingLabel(String sku);

    /** Faktura za zamówienie (kontekst księgowy). */
    InvoiceView invoice(List<OrderLine> lines);

    /** Faktura korygująca za zwrócone pozycje - kwoty ujemne. */
    InvoiceView correction(List<OrderLine> returnedLines);

    /** Wartość brutto oferty pro forma, bez wystawiania faktury. */
    BigDecimal proformaGross(List<OrderLine> lines);
}
