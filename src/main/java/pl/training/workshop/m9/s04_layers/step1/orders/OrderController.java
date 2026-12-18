package pl.training.workshop.m9.s04_layers.step1.orders;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m9.s04_layers.HttpResponse;

/** Kontroler HTTP: tylko parsowanie formularza i tłumaczenie wyniku na odpowiedź. Reguł już tu nie ma. */
public class OrderController {
    private final SqlOrderDao dao;

    public OrderController(SqlOrderDao dao) {
        this.dao = dao;
    }

    public HttpResponse handle(Map<String, String> form) {
        List<OrderLine> lines;
        try {
            lines = parseLines(form.getOrDefault("lines", ""));
        } catch (IllegalArgumentException e) {
            return new HttpResponse(400, e.getMessage());
        }
        try {
            Order order = Order.place(dao, form.get("customer"), lines);
            order.save();
            return new HttpResponse(201, "created " + order.id() + " total=" + order.total());
        } catch (OrderRejected e) {
            return new HttpResponse(400, e.getMessage());
        }
    }

    /** Format {@code "P1:2:19.99;P2:1:5.00"} należy do kanału: zniknąłby po zmianie protokołu. */
    static List<OrderLine> parseLines(String raw) {
        List<OrderLine> lines = new ArrayList<>();
        if (raw.isBlank()) {
            return lines;
        }
        for (String part : raw.split(";")) {
            String[] fields = part.split(":");
            if (fields.length != 3 || !fields[1].matches("-?\\d+") || !fields[2].matches("\\d+(\\.\\d+)?")) {
                throw new IllegalArgumentException("bad line: " + part);
            }
            lines.add(new OrderLine(fields[0], Integer.parseInt(fields[1]), new BigDecimal(fields[2])));
        }
        return lines;
    }
}
