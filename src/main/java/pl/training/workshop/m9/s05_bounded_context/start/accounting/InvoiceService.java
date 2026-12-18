package pl.training.workshop.m9.s05_bounded_context.start.accounting;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s05_bounded_context.InvoiceLine;
import pl.training.workshop.m9.s05_bounded_context.InvoiceView;
import pl.training.workshop.m9.s05_bounded_context.OrderLine;
import pl.training.workshop.m9.s05_bounded_context.start.shared.Money;
import pl.training.workshop.m9.s05_bounded_context.start.shared.Product;
import pl.training.workshop.m9.s05_bounded_context.start.shared.ProductRepository;

/** Faktura: stawka VAT wynika z kategorii katalogu - reguła zapisana tu po raz pierwszy (switch). */
public class InvoiceService {
    private final ProductRepository products;

    public InvoiceService(ProductRepository products) {
        this.products = products;
    }

    public InvoiceView issue(List<OrderLine> orderLines) {
        List<InvoiceLine> lines = new ArrayList<>();
        for (OrderLine line : orderLines) {
            Product product = products.find(line.sku());
            BigDecimal rate = switch (product.getCategory()) {
                case "books" -> new BigDecimal("0.05");
                case "food" -> new BigDecimal("0.08");
                default -> new BigDecimal("0.23");
            };
            Money net = Money.of(line.unitNet()).times(line.quantity());
            Money vat = net.percent(rate);
            lines.add(new InvoiceLine(product.getSku(), product.getName(), rate, line.quantity(),
                    net.amount(), vat.amount(), product.getRevenueAccount()));
        }
        return InvoiceView.of("FAKTURA", lines);
    }
}
