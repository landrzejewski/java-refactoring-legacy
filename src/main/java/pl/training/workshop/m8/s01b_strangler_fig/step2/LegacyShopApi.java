package pl.training.workshop.m8.s01b_strangler_fig.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Optional;

import pl.training.workshop.m8.s01b_strangler_fig.OrderRow;
import pl.training.workshop.m8.s01b_strangler_fig.Request;
import pl.training.workshop.m8.s01b_strangler_fig.ShopApi;
import pl.training.workshop.m8.s01b_strangler_fig.ShopDatabase;

/**
 * Stary system: wszystkie operacje API w jednej klasie, kwoty na {@code double}, format odpowiedzi sklejany
 * ręcznie. Klienci parsują te odpowiedzi, więc format jest kontraktem.
 */
public class LegacyShopApi implements ShopApi {
    private final ShopDatabase db;

    public LegacyShopApi(ShopDatabase db) {
        this.db = db;
    }

    @Override
    public String handle(Request request) {
        db.logAccess("legacy", request.operation());
        if (request.operation().equals("placeOrder")) {
            return placeOrder(request);
        } else if (request.operation().equals("cancelOrder")) {
            return cancelOrder(request);
        } else if (request.operation().equals("orderStatus")) {
            return orderStatus(request);
        }
        return "ERR unknown operation " + request.operation();
    }

    private String placeOrder(Request r) {
        String customer = r.param("customer");
        if (customer == null || customer.isBlank()) {
            return "ERR missing customer";
        }
        BigDecimal price = db.price(r.param("sku"));
        if (price == null) {
            return "ERR unknown product " + r.param("sku");
        }
        int qty = Integer.parseInt(r.params().getOrDefault("qty", "0"));
        if (qty <= 0) {
            return "ERR empty order";
        }
        double total = price.doubleValue() * qty;
        if (qty > 10) {
            total = total * 0.95; // rabat ilościowy - nie ma go w żadnej specyfikacji
        }
        total = Math.round(total * 100) / 100.0;
        String id = db.nextOrderId();
        db.save(new OrderRow(id, customer, r.param("sku"), qty,
                BigDecimal.valueOf(total).setScale(2, RoundingMode.HALF_UP), "NEW"));
        return "OK " + id + " " + String.format(Locale.ROOT, "%.2f", total);
    }

    private String cancelOrder(Request r) {
        Optional<OrderRow> row = db.order(r.param("id"));
        if (row.isEmpty()) {
            return "ERR unknown order " + r.param("id");
        }
        if (!row.get().status().equals("NEW")) {
            return "ERR cannot cancel " + r.param("id");
        }
        db.save(row.get().withStatus("CANCELLED"));
        return "OK";
    }

    private String orderStatus(Request r) {
        Optional<OrderRow> row = db.order(r.param("id"));
        if (row.isEmpty()) {
            return "ERR unknown order " + r.param("id");
        }
        OrderRow o = row.get();
        return o.id() + ";" + o.status() + ";" + String.format(Locale.ROOT, "%.2f", o.total().doubleValue());
    }
}
