package pl.training.workshop.m9.s05_bounded_context.step5.accounting;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s05_bounded_context.InvoiceLine;
import pl.training.workshop.m9.s05_bounded_context.InvoiceView;
import pl.training.workshop.m9.s05_bounded_context.OrderLine;
import pl.training.workshop.m9.s05_bounded_context.step5.shared.Money;

/** Korekta za zwrot: stawka z pozycji księgowej, bez własnej kopii reguły. */
public class CorrectionService {
    private final CatalogTranslator catalog;

    public CorrectionService(CatalogTranslator catalog) {
        this.catalog = catalog;
    }

    public InvoiceView correct(List<OrderLine> returnedLines) {
        List<InvoiceLine> lines = new ArrayList<>();
        for (OrderLine line : returnedLines) {
            InvoiceItem item = catalog.itemFor(line.sku());
            Money net = Money.of(line.unitNet()).times(line.quantity()).negate();
            Money vat = net.percent(item.taxRate().rate());
            lines.add(new InvoiceLine(item.sku(), item.name(), item.taxRate().rate(), line.quantity(),
                    net.amount(), vat.amount(), item.revenueAccount()));
        }
        return InvoiceView.of("KOREKTA", lines);
    }
}
