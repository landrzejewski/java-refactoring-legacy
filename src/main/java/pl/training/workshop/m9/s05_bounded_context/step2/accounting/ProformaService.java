package pl.training.workshop.m9.s05_bounded_context.step2.accounting;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m9.s05_bounded_context.OrderLine;
import pl.training.workshop.m9.s05_bounded_context.step2.shared.Money;
import pl.training.workshop.m9.s05_bounded_context.step2.shared.Product;
import pl.training.workshop.m9.s05_bounded_context.step2.shared.ProductRepository;

/** Pro forma: ta sama reguła po raz trzeci, jako mapa z wartością domyślną. */
public class ProformaService {
    private static final Map<String, String> RATES = Map.of("books", "0.05", "food", "0.08");

    private final ProductRepository products;

    public ProformaService(ProductRepository products) {
        this.products = products;
    }

    public BigDecimal gross(List<OrderLine> orderLines) {
        Money gross = Money.ZERO;
        for (OrderLine line : orderLines) {
            Product product = products.find(line.sku());
            BigDecimal rate = new BigDecimal(RATES.getOrDefault(product.getCategory(), "0.23"));
            Money net = Money.of(line.unitNet()).times(line.quantity());
            gross = gross.plus(net).plus(net.percent(rate));
        }
        return gross.amount();
    }
}
