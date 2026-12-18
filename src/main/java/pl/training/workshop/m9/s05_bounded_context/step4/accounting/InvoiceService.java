package pl.training.workshop.m9.s05_bounded_context.step4.accounting;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s05_bounded_context.InvoiceLine;
import pl.training.workshop.m9.s05_bounded_context.InvoiceView;
import pl.training.workshop.m9.s05_bounded_context.OrderLine;
import pl.training.workshop.m9.s05_bounded_context.step4.shared.Money;

/** Krok 2: faktura dostaje pozycję od tłumacza i nie zna już modelu katalogu. */
public class InvoiceService {
    private final CatalogTranslator catalog;

    public InvoiceService(CatalogTranslator catalog) {
        this.catalog = catalog;
    }

    public InvoiceView issue(List<OrderLine> orderLines) {
        List<InvoiceLine> lines = new ArrayList<>();
        for (OrderLine line : orderLines) {
            InvoiceItem item = catalog.itemFor(line.sku());
            Money net = Money.of(line.unitNet()).times(line.quantity());
            Money vat = net.percent(item.taxRate().rate());
            lines.add(new InvoiceLine(item.sku(), item.name(), item.taxRate().rate(), line.quantity(),
                    net.amount(), vat.amount(), item.revenueAccount()));
        }
        return InvoiceView.of("FAKTURA", lines);
    }
}
