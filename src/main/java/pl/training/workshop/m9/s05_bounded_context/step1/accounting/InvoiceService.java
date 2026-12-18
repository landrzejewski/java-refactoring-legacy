package pl.training.workshop.m9.s05_bounded_context.step1.accounting;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s05_bounded_context.InvoiceLine;
import pl.training.workshop.m9.s05_bounded_context.InvoiceView;
import pl.training.workshop.m9.s05_bounded_context.OrderLine;
import pl.training.workshop.m9.s05_bounded_context.step1.shared.Money;
import pl.training.workshop.m9.s05_bounded_context.step1.shared.Product;
import pl.training.workshop.m9.s05_bounded_context.step1.shared.ProductRepository;

/**
 * Krok 1: faktura liczy już na własnym modelu księgowości ({@link InvoiceItem}, {@link TaxRate}).
 * Zamiana kategorii na stawkę jest jeszcze tutaj - przeniesie ją krok 2.
 */
public class InvoiceService {
    private final ProductRepository products;

    public InvoiceService(ProductRepository products) {
        this.products = products;
    }

    public InvoiceView issue(List<OrderLine> orderLines) {
        List<InvoiceLine> lines = new ArrayList<>();
        for (OrderLine line : orderLines) {
            Product product = products.find(line.sku());
            InvoiceItem item = new InvoiceItem(product.getSku(), product.getName(),
                    switch (product.getCategory()) {
                        case "books" -> TaxRate.REDUCED_5;
                        case "food" -> TaxRate.REDUCED_8;
                        default -> TaxRate.STANDARD_23;
                    },
                    product.getRevenueAccount());
            Money net = Money.of(line.unitNet()).times(line.quantity());
            Money vat = net.percent(item.taxRate().rate());
            lines.add(new InvoiceLine(item.sku(), item.name(), item.taxRate().rate(), line.quantity(),
                    net.amount(), vat.amount(), item.revenueAccount()));
        }
        return InvoiceView.of("FAKTURA", lines);
    }
}
