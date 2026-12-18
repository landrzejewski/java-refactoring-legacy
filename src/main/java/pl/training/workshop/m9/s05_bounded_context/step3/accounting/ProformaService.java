package pl.training.workshop.m9.s05_bounded_context.step3.accounting;

import java.math.BigDecimal;
import java.util.List;

import pl.training.workshop.m9.s05_bounded_context.OrderLine;
import pl.training.workshop.m9.s05_bounded_context.step3.shared.Money;

/** Pro forma: stawka z pozycji księgowej, bez własnej mapy kategorii. */
public class ProformaService {
    private final CatalogTranslator catalog;

    public ProformaService(CatalogTranslator catalog) {
        this.catalog = catalog;
    }

    public BigDecimal gross(List<OrderLine> orderLines) {
        Money gross = Money.ZERO;
        for (OrderLine line : orderLines) {
            InvoiceItem item = catalog.itemFor(line.sku());
            Money net = Money.of(line.unitNet()).times(line.quantity());
            gross = gross.plus(net).plus(net.percent(item.taxRate().rate()));
        }
        return gross.amount();
    }
}
