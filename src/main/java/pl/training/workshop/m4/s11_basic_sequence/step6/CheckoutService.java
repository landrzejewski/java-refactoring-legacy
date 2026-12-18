package pl.training.workshop.m4.s11_basic_sequence.step6;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m4.s11_basic_sequence.Mailer;
import pl.training.workshop.m4.s11_basic_sequence.PaymentGateway;
import pl.training.workshop.m4.s11_basic_sequence.ShopCheckout;

/**
 * Krok 6: hermetyzacja (4.7-4.9). Produkt i klient chronią swój stan: serwis wydaje polecenia
 * ({@code take}, {@code registerOrder}) i zadaje pytania ({@code hasAtLeast}, {@code isLowStock}), zamiast
 * czytać i zapisywać pola. Każdy z sześciu kroków zostawił działający program i zielone testy.
 */
public class CheckoutService implements ShopCheckout {
    private static final int WHOLESALE_MIN_ITEMS = 10;
    private static final BigDecimal WHOLESALE_PRICE_FACTOR = new BigDecimal("0.95");
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("200");
    private static final BigDecimal SHIPPING_FEE = new BigDecimal("14.99");
    private static final String WAREHOUSE_EMAIL = "magazyn@shop.example";

    private final PaymentGateway gateway;
    private final Mailer mailer;
    private final Map<String, Product> products = new HashMap<>();
    private final Map<String, Customer> customers = new HashMap<>();
    private final WelcomeCoupon welcomeCoupon = new WelcomeCoupon();
    private int orderSequence;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CheckoutService(PaymentGateway gateway, Mailer mailer) {
        this.gateway = gateway;
        this.mailer = mailer;
    }

    @Override
    public void addProduct(String sku, String name, BigDecimal price, int stock) {
        products.put(sku, new Product(sku, name, price, stock));
    }

    @Override
    public void addCustomer(String customerId, String email) {
        customers.put(customerId, new Customer(customerId, email));
    }

    @Override
    public String placeOrder(String customerId, List<String> skus, List<Integer> quantities, String couponCode) {
        Customer customer = validate(customerId, skus, quantities);
        BigDecimal total = discountedSubtotal(skus, quantities);
        if (welcomeCoupon.appliesTo(couponCode, customer)) {
            total = welcomeCoupon.applyTo(total);
        }
        final BigDecimal shipping = shippingFor(total);
        total = total.add(shipping);
        charge(customerId, total);
        releaseStock(skus, quantities);
        return confirm(customer, total, shipping);
    }

    private Customer validate(String customerId, List<String> skus, List<Integer> quantities) {
        if (skus == null || skus.isEmpty()) {
            throw new IllegalArgumentException("puste zamówienie");
        }
        Customer customer = customers.get(customerId);
        if (customer == null) {
            throw new IllegalArgumentException("nieznany klient " + customerId);
        }
        for (int i = 0; i < skus.size(); i++) {
            Product product = products.get(skus.get(i));
            if (product == null) {
                throw new IllegalArgumentException("nieznany produkt " + skus.get(i));
            }
            if (!product.hasAtLeast(quantities.get(i))) {
                throw new IllegalStateException("brak towaru " + product.sku());
            }
        }
        return customer;
    }

    private BigDecimal discountedSubtotal(List<String> skus, List<Integer> quantities) {
        final BigDecimal subtotal = subtotal(skus, quantities);
        if (itemCount(quantities) >= WHOLESALE_MIN_ITEMS) {
            return subtotal.multiply(WHOLESALE_PRICE_FACTOR).setScale(2, RoundingMode.HALF_UP);
        }
        return subtotal;
    }

    private BigDecimal subtotal(List<String> skus, List<Integer> quantities) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (int i = 0; i < skus.size(); i++) {
            Product product = products.get(skus.get(i));
            subtotal = subtotal.add(product.priceFor(quantities.get(i)));
        }
        return subtotal;
    }

    private int itemCount(List<Integer> quantities) {
        int itemCount = 0;
        for (int quantity : quantities) {
            itemCount += quantity;
        }
        return itemCount;
    }

    private BigDecimal shippingFor(BigDecimal total) {
        return total.compareTo(FREE_SHIPPING_THRESHOLD) >= 0 ? BigDecimal.ZERO : SHIPPING_FEE;
    }

    private void charge(String customerId, BigDecimal total) {
        if (!gateway.charge(customerId, total)) {
            throw new IllegalStateException("płatność odrzucona dla " + customerId);
        }
    }

    private void releaseStock(List<String> skus, List<Integer> quantities) {
        for (int i = 0; i < skus.size(); i++) {
            Product product = products.get(skus.get(i));
            product.take(quantities.get(i));
            if (product.isLowStock()) {
                mailer.send(WAREHOUSE_EMAIL, "Niski stan", product.sku() + " zostało " + product.stock());
            }
        }
    }

    private String confirm(Customer customer, BigDecimal total, BigDecimal shipping) {
        orderSequence++;
        String orderId = "ZAM-" + orderSequence;
        customer.registerOrder();
        mailer.send(customer.email(), "Zamówienie " + orderId,
                "Do zapłaty " + total + " zł, w tym dostawa " + shipping + " zł");
        return orderId;
    }

    @Override
    public int stockOf(String sku) {
        return products.get(sku).stock();
    }

    @Override
    public int ordersOf(String customerId) {
        return customers.get(customerId).orders();
    }
}
