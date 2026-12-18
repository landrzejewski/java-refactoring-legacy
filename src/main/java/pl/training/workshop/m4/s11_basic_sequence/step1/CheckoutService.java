package pl.training.workshop.m4.s11_basic_sequence.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m4.s11_basic_sequence.Mailer;
import pl.training.workshop.m4.s11_basic_sequence.PaymentGateway;
import pl.training.workshop.m4.s11_basic_sequence.ShopCheckout;

/**
 * Krok 1: kod produkcyjny bez zmian. Krok polega na napisaniu testów charakteryzujących
 * ({@code CheckoutCharacterizationTest}) i zatwierdzeniu wyniku wzorcowego
 * {@code approved/m4-s11-checkout-day.txt}. Od teraz każdy następny krok kończy się zielonymi testami.
 */
public class CheckoutService implements ShopCheckout {
    private final PaymentGateway gateway;
    private final Mailer mailer;
    private final Map<String, Product> products = new HashMap<>();
    private final Map<String, Customer> customers = new HashMap<>();
    private int seq;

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
    public String placeOrder(String cid, List<String> skus, List<Integer> qs, String c) {
        if (skus == null || skus.isEmpty()) {
            throw new IllegalArgumentException("puste zamówienie");
        }
        Customer cu = customers.get(cid);
        if (cu == null) {
            throw new IllegalArgumentException("nieznany klient " + cid);
        }
        BigDecimal t = BigDecimal.ZERO;
        int n = 0;
        for (int i = 0; i < skus.size(); i++) {
            Product p = products.get(skus.get(i));
            if (p == null) {
                throw new IllegalArgumentException("nieznany produkt " + skus.get(i));
            }
            if (p.stock < qs.get(i)) {
                throw new IllegalStateException("brak towaru " + p.sku);
            }
            t = t.add(p.price.multiply(BigDecimal.valueOf(qs.get(i))));
            n += qs.get(i);
        }
        // rabat ilościowy
        if (n >= 10) {
            t = t.multiply(new BigDecimal("0.95")).setScale(2, RoundingMode.HALF_UP);
        }
        // kupon powitalny
        boolean ok = check(cu, c);
        if (ok) {
            t = t.subtract(new BigDecimal("20.00")).max(BigDecimal.ZERO);
        }
        // dostawa
        BigDecimal s = t.compareTo(new BigDecimal("200")) >= 0 ? BigDecimal.ZERO : new BigDecimal("14.99");
        t = t.add(s);
        // płatność
        if (!gateway.charge(cid, t)) {
            throw new IllegalStateException("płatność odrzucona dla " + cid);
        }
        // stany magazynowe
        for (int i = 0; i < skus.size(); i++) {
            Product p = products.get(skus.get(i));
            p.stock = p.stock - qs.get(i);
            if (p.stock < 5) {
                mailer.send("magazyn@shop.example", "Niski stan", p.sku + " zostało " + p.stock);
            }
        }
        // zapis i potwierdzenie
        seq++;
        String id = "ZAM-" + seq;
        cu.orders = cu.orders + 1;
        mailer.send(cu.email, "Zamówienie " + id, "Do zapłaty " + t + " zł, w tym dostawa " + s + " zł");
        return id;
    }

    private boolean check(Customer cu, String c) {
        return c != null && c.equals("WITAJ20") && cu.orders == 0;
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
