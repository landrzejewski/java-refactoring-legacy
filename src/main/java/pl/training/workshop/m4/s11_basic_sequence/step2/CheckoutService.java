package pl.training.workshop.m4.s11_basic_sequence.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m4.s11_basic_sequence.Mailer;
import pl.training.workshop.m4.s11_basic_sequence.PaymentGateway;
import pl.training.workshop.m4.s11_basic_sequence.ShopCheckout;

/**
 * Krok 2: nazwy zmiennych lokalnych (⇧F6) i nazwane stałe (⌥⌘C, 4.4 i 4.10). Kod zaczyna mówić językiem
 * sklepu, choć jego struktura jest ta sama. Komentarze, które tylko tłumaczyły skróty, zniknęły.
 */
public class CheckoutService implements ShopCheckout {
    private static final int WHOLESALE_MIN_ITEMS = 10;
    private static final BigDecimal WHOLESALE_PRICE_FACTOR = new BigDecimal("0.95");
    private static final String WELCOME_COUPON = "WITAJ20";
    private static final BigDecimal WELCOME_DISCOUNT = new BigDecimal("20.00");
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("200");
    private static final BigDecimal SHIPPING_FEE = new BigDecimal("14.99");
    private static final int LOW_STOCK_LEVEL = 5;
    private static final String WAREHOUSE_EMAIL = "magazyn@shop.example";

    private final PaymentGateway gateway;
    private final Mailer mailer;
    private final Map<String, Product> products = new HashMap<>();
    private final Map<String, Customer> customers = new HashMap<>();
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
        if (skus == null || skus.isEmpty()) {
            throw new IllegalArgumentException("puste zamówienie");
        }
        Customer customer = customers.get(customerId);
        if (customer == null) {
            throw new IllegalArgumentException("nieznany klient " + customerId);
        }
        BigDecimal total = BigDecimal.ZERO;
        int itemCount = 0;
        for (int i = 0; i < skus.size(); i++) {
            Product product = products.get(skus.get(i));
            if (product == null) {
                throw new IllegalArgumentException("nieznany produkt " + skus.get(i));
            }
            if (product.stock < quantities.get(i)) {
                throw new IllegalStateException("brak towaru " + product.sku);
            }
            total = total.add(product.price.multiply(BigDecimal.valueOf(quantities.get(i))));
            itemCount += quantities.get(i);
        }
        if (itemCount >= WHOLESALE_MIN_ITEMS) {
            total = total.multiply(WHOLESALE_PRICE_FACTOR).setScale(2, RoundingMode.HALF_UP);
        }
        boolean ok = check(customer, couponCode);
        if (ok) {
            total = total.subtract(WELCOME_DISCOUNT).max(BigDecimal.ZERO);
        }
        BigDecimal shipping = total.compareTo(FREE_SHIPPING_THRESHOLD) >= 0 ? BigDecimal.ZERO : SHIPPING_FEE;
        total = total.add(shipping);
        if (!gateway.charge(customerId, total)) {
            throw new IllegalStateException("płatność odrzucona dla " + customerId);
        }
        for (int i = 0; i < skus.size(); i++) {
            Product product = products.get(skus.get(i));
            product.stock = product.stock - quantities.get(i);
            if (product.stock < LOW_STOCK_LEVEL) {
                mailer.send(WAREHOUSE_EMAIL, "Niski stan", product.sku + " zostało " + product.stock);
            }
        }
        orderSequence++;
        String orderId = "ZAM-" + orderSequence;
        customer.orders = customer.orders + 1;
        mailer.send(customer.email, "Zamówienie " + orderId,
                "Do zapłaty " + total + " zł, w tym dostawa " + shipping + " zł");
        return orderId;
    }

    private boolean check(Customer cu, String c) {
        return c != null && c.equals(WELCOME_COUPON) && cu.orders == 0;
    }

    @Override
    public int stockOf(String sku) {
        return products.get(sku).stock;
    }

    @Override
    public int ordersOf(String customerId) {
        return customers.get(customerId).orders;
    }
}
