package pl.training.workshop.m9.s05_bounded_context.step2.accounting;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s05_bounded_context.InvoiceLine;
import pl.training.workshop.m9.s05_bounded_context.InvoiceView;
import pl.training.workshop.m9.s05_bounded_context.OrderLine;
import pl.training.workshop.m9.s05_bounded_context.step2.shared.Money;
import pl.training.workshop.m9.s05_bounded_context.step2.shared.Product;
import pl.training.workshop.m9.s05_bounded_context.step2.shared.ProductRepository;

/** Korekta za zwrot: ta sama reguła „kategoria na stawkę” po raz drugi, tym razem łańcuchem if. */
public class CorrectionService {
    private final ProductRepository products;

    public CorrectionService(ProductRepository products) {
        this.products = products;
    }

    public InvoiceView correct(List<OrderLine> returnedLines) {
        List<InvoiceLine> lines = new ArrayList<>();
        for (OrderLine line : returnedLines) {
            Product product = products.find(line.sku());
            BigDecimal rate;
            if ("books".equals(product.getCategory())) {
                rate = new BigDecimal("0.05");
            } else if ("food".equals(product.getCategory())) {
                rate = new BigDecimal("0.08");
            } else {
                rate = new BigDecimal("0.23");
            }
            Money net = Money.of(line.unitNet()).times(line.quantity()).negate();
            Money vat = net.percent(rate);
            lines.add(new InvoiceLine(product.getSku(), product.getName(), rate, line.quantity(),
                    net.amount(), vat.amount(), product.getRevenueAccount()));
        }
        return InvoiceView.of("KOREKTA", lines);
    }
}
