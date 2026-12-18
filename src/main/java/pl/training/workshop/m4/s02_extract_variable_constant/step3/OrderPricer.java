package pl.training.workshop.m4.s02_extract_variable_constant.step3;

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
 * Krok 3: liczby dostały nazwy według roli (⌥⌘C, „Replace all occurrences” dla stawki VAT).
 *
 * <p>Stawka VAT ma teraz jedno miejsce definicji. Stałe {@code BigDecimal} tworzymy z napisu, tak jak
 * literały, które zastępują. {@code SHIPPING_CAP} ustala dział sprzedaży: jeśli ma się zmieniać bez wydania,
 * jego miejsce jest w konfiguracji, nie w stałej.
 */
public class OrderPricer implements Pricing {
    private static final BigDecimal VAT_RATE = new BigDecimal("0.23");
    private static final int BULK_THRESHOLD = 500;
    private static final BigDecimal BULK_DISCOUNT_RATE = new BigDecimal("0.05");
    private static final BigDecimal SHIPPING_RATE = new BigDecimal("0.1");
    private static final BigDecimal SHIPPING_CAP = new BigDecimal("100");
    private static final int LOYALTY_MIN_POINTS = 1000;
    private static final BigDecimal LOYALTY_PRICE_FACTOR = new BigDecimal("0.98");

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
        final BigDecimal quantityDiscount = BigDecimal.valueOf(Math.max(0, order.quantity() - BULK_THRESHOLD))
                .multiply(order.itemPrice()).multiply(BULK_DISCOUNT_RATE);
        final BigDecimal shipping = basePrice.multiply(SHIPPING_RATE).min(SHIPPING_CAP);
        BigDecimal net = basePrice.subtract(quantityDiscount).add(shipping);
        final boolean loyal = customer != null && customer.loyaltyPoints() > LOYALTY_MIN_POINTS;
        if (loyal) {
            net = net.multiply(LOYALTY_PRICE_FACTOR);
        }
        net = net.setScale(2, RoundingMode.HALF_UP);

        BigDecimal vat = new BigDecimal("0.00");
        BigDecimal gross = net;
        if (EU_COUNTRIES.contains(order.country())) {
            vat = net.multiply(VAT_RATE).setScale(2, RoundingMode.HALF_UP);
            gross = net.multiply(BigDecimal.ONE.add(VAT_RATE)).setScale(2, RoundingMode.HALF_UP);
        }

        String number = "Q-" + numbers.next();
        String label = "Wycena " + number + " dla " + (customer == null ? "gościa" : customer.name());
        return new Quote(number, label, net, vat, gross);
    }
}
