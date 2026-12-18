package pl.training.exercises.m5.ex00a_archived_order.start;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m5.ex00a_archived_order.FulfillmentOperations;
import pl.training.exercises.m5.ex00a_archived_order.HistoricalOrder;
import pl.training.exercises.m5.ex00a_archived_order.OrderOperations;
import pl.training.exercises.m5.ex00a_archived_order.Courier;

/** Dział realizacji: jedna lista zamówień bieżących i historycznych, filtrowana przez {@code instanceof}. */
public class Fulfillment implements FulfillmentOperations {
    private final List<Order> orders = new ArrayList<>();
    private final ShippingService shipping;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Fulfillment(Courier courier) {
        this.shipping = new ShippingService(courier);
    }

    @Override
    public OrderOperations place(String number, String address, List<BigDecimal> lineAmounts) {
        Order order = new Order(number, address, lineAmounts);
        orders.add(order);
        return order;
    }

    @Override
    public HistoricalOrder importHistorical(String number, int year, List<BigDecimal> lineAmounts) {
        ArchivedOrder archived = new ArchivedOrder(number, year, lineAmounts);
        orders.add(archived);
        return archived;
    }

    @Override
    public int shipAll() {
        int count = 0;
        for (Order order : orders) {
            if (!(order instanceof ArchivedOrder) && !order.isShipped()) {
                shipping.ship(order);
                count++;
            }
        }
        return count;
    }

    @Override
    public BigDecimal revenue(int year) {
        BigDecimal revenue = BigDecimal.ZERO;
        for (Order order : orders) {
            if (order instanceof ArchivedOrder archived && archived.year() == year) {
                revenue = revenue.add(order.total());
            }
        }
        return revenue;
    }
}
