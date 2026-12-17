package pl.training.exercises.m9.ex02_order_aggregate.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.exercises.m9.ex02_order_aggregate.OrderDesk;

public class PurchaseOrderService implements OrderDesk {

    private final Map<String, PurchaseOrder> orders = new LinkedHashMap<>();

    @Override
    public String open(String customer) {
        PurchaseOrder order = new PurchaseOrder();
        order.setId("PO-" + (orders.size() + 1));
        order.setCustomer(customer);
        order.setStatus("DRAFT");
        orders.put(order.getId(), order);
        return order.getId();
    }

    @Override
    public String addItem(String orderId, String sku, int quantity, BigDecimal unitPrice) {
        PurchaseOrder order = orders.get(orderId);
        if (order == null) {
            return "ERROR: nieznane zamowienie " + orderId;
        }
        if (quantity < 1 || quantity > 100) {
            return "ERROR: ilosc poza zakresem";
        }
        if (unitPrice.signum() <= 0) {
            return "ERROR: cena musi byc dodatnia";
        }
        if (order.getStatus().equals("CONFIRMED")) {
            return "ERROR: zamowienie zatwierdzone";
        }
        for (OrderLine line : order.getLines()) {
            if (line.getSku().equals(sku)) {
                if (line.getUnitPrice().compareTo(unitPrice) != 0) {
                    return "ERROR: inna cena dla " + sku;
                }
                if (line.getQuantity() + quantity > 100) {
                    return "ERROR: ilosc poza zakresem";
                }
                line.setQuantity(line.getQuantity() + quantity);
                order.setTotal(order.getTotal().add(unitPrice.multiply(BigDecimal.valueOf(quantity))));
                return "OK";
            }
        }
        if (order.getLines().size() >= 5) {
            return "ERROR: limit 5 pozycji";
        }
        OrderLine line = new OrderLine();
        line.setSku(sku);
        line.setQuantity(quantity);
        line.setUnitPrice(unitPrice);
        order.getLines().add(line);
        order.setTotal(order.getTotal().add(unitPrice.multiply(BigDecimal.valueOf(quantity))));
        return "OK";
    }

    @Override
    public String changeQuantity(String orderId, String sku, int quantity) {
        PurchaseOrder order = orders.get(orderId);
        if (order == null) {
            return "ERROR: nieznane zamowienie " + orderId;
        }
        if (quantity < 1 || quantity > 100) {
            return "ERROR: ilosc poza zakresem";
        }
        if (order.getStatus().equals("CONFIRMED")) {
            return "ERROR: zamowienie zatwierdzone";
        }
        for (OrderLine line : order.getLines()) {
            if (line.getSku().equals(sku)) {
                BigDecimal difference = line.getUnitPrice().multiply(BigDecimal.valueOf(quantity - line.getQuantity()));
                line.setQuantity(quantity);
                order.setTotal(order.getTotal().add(difference));
                return "OK";
            }
        }
        return "ERROR: brak pozycji " + sku;
    }

    @Override
    public String removeItem(String orderId, String sku) {
        PurchaseOrder order = orders.get(orderId);
        if (order == null) {
            return "ERROR: nieznane zamowienie " + orderId;
        }
        if (order.getStatus().equals("CONFIRMED")) {
            return "ERROR: zamowienie zatwierdzone";
        }
        for (OrderLine line : order.getLines()) {
            if (line.getSku().equals(sku)) {
                order.getLines().remove(line);
                order.setTotal(order.getTotal().subtract(line.getUnitPrice().multiply(BigDecimal.valueOf(line.getQuantity()))));
                return "OK";
            }
        }
        return "ERROR: brak pozycji " + sku;
    }

    @Override
    public String confirm(String orderId) {
        PurchaseOrder order = orders.get(orderId);
        if (order == null) {
            return "ERROR: nieznane zamowienie " + orderId;
        }
        if (order.getStatus().equals("CONFIRMED")) {
            return "ERROR: zamowienie zatwierdzone";
        }
        if (order.getLines().isEmpty()) {
            return "ERROR: puste zamowienie";
        }
        if (order.getTotal().compareTo(new BigDecimal("50.00")) < 0) {
            return "ERROR: minimalna wartosc 50.00";
        }
        order.setStatus("CONFIRMED");
        return "ZATWIERDZONO " + orderId + " razem " + order.getTotal().setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String summary(String orderId) {
        PurchaseOrder order = orders.get(orderId);
        if (order == null) {
            return "ERROR: nieznane zamowienie " + orderId;
        }
        StringBuilder text = new StringBuilder();
        text.append(order.getId()).append(" ").append(order.getCustomer()).append(" ")
                .append(order.getStatus().equals("CONFIRMED") ? "ZATWIERDZONE" : "SZKIC").append(": ");
        if (order.getLines().isEmpty()) {
            text.append("brak pozycji");
        }
        for (int i = 0; i < order.getLines().size(); i++) {
            OrderLine line = order.getLines().get(i);
            if (i > 0) {
                text.append(", ");
            }
            text.append(line.getSku()).append(" x").append(line.getQuantity())
                    .append(" po ").append(line.getUnitPrice().setScale(2, RoundingMode.HALF_UP));
        }
        text.append("; razem ").append(order.getTotal().setScale(2, RoundingMode.HALF_UP));
        return text.toString();
    }
}
