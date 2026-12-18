package pl.training.workshop.m9.s05_bounded_context.start;

import java.math.BigDecimal;
import java.util.List;

import pl.training.workshop.m9.s05_bounded_context.InvoiceView;
import pl.training.workshop.m9.s05_bounded_context.OrderLine;
import pl.training.workshop.m9.s05_bounded_context.ShopOperations;
import pl.training.workshop.m9.s05_bounded_context.start.accounting.CorrectionService;
import pl.training.workshop.m9.s05_bounded_context.start.accounting.InvoiceService;
import pl.training.workshop.m9.s05_bounded_context.start.accounting.ProformaService;
import pl.training.workshop.m9.s05_bounded_context.start.catalog.CatalogService;
import pl.training.workshop.m9.s05_bounded_context.start.shared.Money;
import pl.training.workshop.m9.s05_bounded_context.start.shared.ProductRepository;
import pl.training.workshop.m9.s05_bounded_context.start.warehouse.PickingService;

/**
 * Start: trzy działy pracują na jednym {@code Product} ze wspólnego pakietu {@code shared}.
 * Punkt wejścia używany przez testy - nie zmieniaj konstruktora ani sygnatur metod kontraktu.
 */
public class ShopApp implements ShopOperations {
    private final ProductRepository products = new ProductRepository();
    private final CatalogService catalog = new CatalogService(products);
    private final PickingService picking = new PickingService(products);
    private final InvoiceService invoices = new InvoiceService(products);
    private final CorrectionService corrections = new CorrectionService(products);
    private final ProformaService proformas = new ProformaService(products);

    public ShopApp() {
    }

    @Override
    public void addProduct(String sku, String name, String category, BigDecimal listPrice,
                           int weightGrams, String location, String revenueAccount) {
        catalog.register(sku, name, category, Money.of(listPrice), weightGrams, location, revenueAccount);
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
