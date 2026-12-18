package pl.training.workshop.m6.s14_singleton.step1;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.workshop.m6.s14_singleton.ShopServices;

/**
 * Korzeń kompozycji sklepu: miejsce, w którym składa się serwisy. W start każdy serwis sam sięga po
 * {@code TaxRegistry.getInstance()}, więc z tej klasy nie widać, że wszystkie zależą od rejestru stawek.
 */
public class ShopAssembly implements ShopServices {
    private final PriceCalculator prices = new PriceCalculator();
    private final InvoiceService invoices = new InvoiceService();
    private final AdminPanel admin = new AdminPanel();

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
