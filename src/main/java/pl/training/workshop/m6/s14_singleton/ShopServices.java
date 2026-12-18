package pl.training.workshop.m6.s14_singleton;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Kontrakt sceny: złożony sklep widziany z zewnątrz. Testy rozmawiają przez niego z {@code ShopAssembly}
 * każdego wariantu. Nie zmieniaj go.
 */
public interface ShopServices {
    /** Cena brutto na stronie produktu ({@code PriceCalculator}). */
    BigDecimal grossPrice(String category, BigDecimal net);

    /** Linia faktury ({@code InvoiceService}). */
    String invoiceLine(String sku, String category, BigDecimal net);

    /** Panel administratora: przeładowanie stawek bez restartu sklepu ({@code AdminPanel}). */
    void reloadRates(Map<String, BigDecimal> rates);
}
