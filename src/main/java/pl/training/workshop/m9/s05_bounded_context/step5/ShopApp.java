package pl.training.workshop.m9.s05_bounded_context.step5;

import java.math.BigDecimal;
import java.util.List;

import pl.training.workshop.m9.s05_bounded_context.InvoiceView;
import pl.training.workshop.m9.s05_bounded_context.OrderLine;
import pl.training.workshop.m9.s05_bounded_context.ShopOperations;
import pl.training.workshop.m9.s05_bounded_context.step5.accounting.CatalogTranslator;
import pl.training.workshop.m9.s05_bounded_context.step5.accounting.CorrectionService;
import pl.training.workshop.m9.s05_bounded_context.step5.accounting.InvoiceService;
import pl.training.workshop.m9.s05_bounded_context.step5.accounting.ProformaService;
import pl.training.workshop.m9.s05_bounded_context.step5.accounting.RevenueAccounts;
import pl.training.workshop.m9.s05_bounded_context.step5.catalog.CatalogService;
import pl.training.workshop.m9.s05_bounded_context.step5.shared.Money;
import pl.training.workshop.m9.s05_bounded_context.step5.warehouse.PickingService;

/**
 * Od kroku 4: wspólny {@code Product} zniknął. Formularz administratora rozdziela dane między konteksty:
 * katalog, magazyn i księgowość przechowują każdy własny model. Wspólne jądro to już tylko {@code Money}.
 * W kroku 5 katalog zmienia swój model, a ta klasa zostaje bez zmian.
 * Punkt wejścia używany przez testy - nie zmieniaj konstruktora ani sygnatur metod kontraktu.
 */
public class ShopApp implements ShopOperations {
    private final CatalogService catalog = new CatalogService();
    private final PickingService picking = new PickingService();
    private final RevenueAccounts accounts = new RevenueAccounts();
    private final CatalogTranslator translator = new CatalogTranslator(catalog, accounts);
    private final InvoiceService invoices = new InvoiceService(translator);
    private final CorrectionService corrections = new CorrectionService(translator);
    private final ProformaService proformas = new ProformaService(translator);

    public ShopApp() {
    }

    @Override
    public void addProduct(String sku, String name, String category, BigDecimal listPrice,
                           int weightGrams, String location, String revenueAccount) {
        catalog.register(sku, name, category, Money.of(listPrice));
        picking.register(sku, weightGrams, location);
        accounts.register(sku, revenueAccount);
    }

    @Override
    public String productPage(String sku) {
        return catalog.productPage(sku);
    }

    @Override
    public String pickingLabel(String sku) {
        return picking.label(sku);
    }

    @Override
    public InvoiceView invoice(List<OrderLine> lines) {
        return invoices.issue(lines);
    }

    @Override
    public InvoiceView correction(List<OrderLine> returnedLines) {
        return corrections.correct(returnedLines);
    }

    @Override
    public BigDecimal proformaGross(List<OrderLine> lines) {
        return proformas.gross(lines);
    }
}
