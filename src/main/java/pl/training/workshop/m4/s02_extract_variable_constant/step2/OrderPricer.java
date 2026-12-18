package pl.training.workshop.m4.s02_extract_variable_constant.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m4.s02_extract_variable_constant.Customer;
import pl.training.workshop.m4.s02_extract_variable_constant.OrderRequest;
import pl.training.workshop.m4.s02_extract_variable_constant.Pricing;
import pl.training.workshop.m4.s02_extract_variable_constant.Quote;
import pl.training.workshop.m4.s02_extract_variable_constant.QuoteNumbers;

/**
 * Krok 2: warunek stałego klienta nazwany zmienną {@code loyal} (⌥⌘V na całym wyrażeniu).
 *
 * <p>Do zmiennej trafia całe wyrażenie razem z ochroną {@code customer != null}. Operator {@code &&} liczy
 * prawą stronę tylko wtedy, gdy lewa jest prawdziwa, więc {@code loyaltyPoints()} nadal nie jest wołane dla
 * gościa. Wyodrębnienie samego {@code customer.loyaltyPoints()} przed warunkiem rzuciłoby NPE.
 */
public class OrderPricer implements Pricing {
    /** Kraje, w których doliczamy VAT. Czyta je też moduł faktur. */
    public static final List<String> EU_COUNTRIES = new ArrayList<>(List.of("PL", "DE", "CZ", "SK"));

    private final QuoteNumbers numbers;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderPricer(QuoteNumbers numbers) {
        this.numbers = numbers;
    }

    @Override
    public Quote quote(OrderRequest order, Customer customer) {
        final BigDecimal basePrice = order.itemPrice().multiply(BigDecimal.valueOf(order.quantity()));
        final BigDecimal quantityDiscount = BigDecimal.valueOf(Math.max(0, order.quantity() - 500))
                .multiply(order.itemPrice()).multiply(new BigDecimal("0.05"));
        final BigDecimal shipping = basePrice.multiply(new BigDecimal("0.1")).min(new BigDecimal("100"));
        BigDecimal net = basePrice.subtract(quantityDiscount).add(shipping);
        final boolean loyal = customer != null && customer.loyaltyPoints() > 1000;
        if (loyal) {
            net = net.multiply(new BigDecimal("0.98"));
        }
        net = net.setScale(2, RoundingMode.HALF_UP);

        BigDecimal vat = new BigDecimal("0.00");
        BigDecimal gross = net;
        if (EU_COUNTRIES.contains(order.country())) {
            vat = net.multiply(new BigDecimal("0.23")).setScale(2, RoundingMode.HALF_UP);
            gross = net.multiply(BigDecimal.ONE.add(new BigDecimal("0.23"))).setScale(2, RoundingMode.HALF_UP);
        }

        String number = "Q-" + numbers.next();
        String label = "Wycena " + number + " dla " + (customer == null ? "gościa" : customer.name());
        return new Quote(number, label, net, vat, gross);
    }
}
