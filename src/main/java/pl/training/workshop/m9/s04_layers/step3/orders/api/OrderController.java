package pl.training.workshop.m9.s04_layers.step3.orders.api;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m9.s04_layers.HttpResponse;
import pl.training.workshop.m9.s04_layers.step3.orders.application.PlaceOrderUseCase;
import pl.training.workshop.m9.s04_layers.step3.orders.application.PlacedOrder;
import pl.training.workshop.m9.s04_layers.step3.orders.domain.OrderLine;
import pl.training.workshop.m9.s04_layers.step3.orders.domain.OrderRejected;

/** Warstwa API: parsowanie formularza, wywołanie przypadku użycia i tłumaczenie wyniku na odpowiedź HTTP. */
public class OrderController {
    private final PlaceOrderUseCase placeOrder;

    public OrderController(PlaceOrderUseCase placeOrder) {
        this.placeOrder = placeOrder;
    }

    public HttpResponse handle(Map<String, String> form) {
        List<OrderLine> lines;
        try {
            lines = parseLines(form.getOrDefault("lines", ""));
        } catch (IllegalArgumentException e) {
            return new HttpResponse(400, e.getMessage());
        }
        try {
            PlacedOrder order = placeOrder.place(form.get("customer"), lines);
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
