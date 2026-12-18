package pl.training.workshop.m9.s04_layers.start.orders;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m9.s04_layers.HttpResponse;

/**
 * Kontroler HTTP, który robi wszystko: parsuje formularz, sprawdza reguły zamówienia, liczy rabat i zapisuje.
 * Każdy nowy kanał (aplikacja mobilna, import pliku) musiałby te reguły powtórzyć.
 */
public class OrderController {
    private final SqlOrderDao dao;

    public OrderController(SqlOrderDao dao) {
        this.dao = dao;
    }

    public HttpResponse handle(Map<String, String> form) {
        // parsowanie formularza
        List<String[]> rows = new ArrayList<>();
        String raw = form.getOrDefault("lines", "");
        if (!raw.isBlank()) {
            for (String part : raw.split(";")) {
                String[] fields = part.split(":");
                if (fields.length != 3 || !fields[1].matches("-?\\d+") || !fields[2].matches("\\d+(\\.\\d+)?")) {
                    return new HttpResponse(400, "bad line: " + part);
                }
                rows.add(fields);
            }
        }
        // reguły zamówienia
        String customer = form.get("customer");
        if (customer == null || customer.isBlank()) {
            return new HttpResponse(400, "missing customer");
        }
        if (rows.isEmpty()) {
            return new HttpResponse(400, "empty order");
        }
        if (rows.size() > 10) {
            return new HttpResponse(400, "too many lines");
        }
        BigDecimal total = BigDecimal.ZERO;
        for (String[] row : rows) {
            int quantity = Integer.parseInt(row[1]);
            if (quantity < 1 || quantity > 50) {
                return new HttpResponse(400, "invalid quantity " + row[0]);
            }
            total = total.add(new BigDecimal(row[2]).multiply(BigDecimal.valueOf(quantity)));
        }
        // rabat 5% od 500 zł
        if (total.compareTo(new BigDecimal("500.00")) >= 0) {
            total = total.multiply(new BigDecimal("0.95"));
        }
        total = total.setScale(2, RoundingMode.HALF_UP);
        // zapis
        Order order = new Order(dao);
        order.setCustomerId(customer);
        order.setTotal(total);
        order.save();
        return new HttpResponse(201, "created " + order.getId() + " total=" + total);
    }
}
