package pl.training.workshop.m6.s14_singleton.step4;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.workshop.m6.s14_singleton.ShopServices;

/**
 * Korzeń kompozycji sklepu (krok 3, bez zmian w kroku 4): tu powstaje JEDEN rejestr stawek i trafia do wszystkich klas, które go
 * potrzebują. Liczba instancji to teraz decyzja tej klasy, a nie globalnego punktu dostępu
 * (slajd „Jedna instancja bez globalnego dostępu”).
 *
 * <p>Przekazujemy żywy rejestr, a nie niezmienną kopię stawek: panel administratora przeładowuje stawki
 * w czasie działania i oba serwisy mają je widzieć od razu.
 */
public class ShopAssembly implements ShopServices {
    private final TaxRegistry registry = new TaxRegistry();
    private final PriceCalculator prices = new PriceCalculator(registry);
    private final InvoiceService invoices = new InvoiceService(registry);
    private final AdminPanel admin = new AdminPanel(registry);

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShopAssembly() {
    }

    @Override
    public BigDecimal grossPrice(String category, BigDecimal net) {
        return prices.grossPrice(category, net);
    }

    @Override
    public String invoiceLine(String sku, String category, BigDecimal net) {
        return invoices.invoiceLine(sku, category, net);
    }

    @Override
    public void reloadRates(Map<String, BigDecimal> rates) {
        admin.reloadTaxRates(rates);
    }
}
