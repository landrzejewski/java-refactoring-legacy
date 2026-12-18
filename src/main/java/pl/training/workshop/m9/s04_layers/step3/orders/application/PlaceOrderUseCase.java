package pl.training.workshop.m9.s04_layers.step3.orders.application;

import java.util.List;

import pl.training.workshop.m9.s04_layers.step3.orders.domain.Order;
import pl.training.workshop.m9.s04_layers.step3.orders.domain.OrderLine;
import pl.training.workshop.m9.s04_layers.step3.orders.domain.OrderRepository;

/**
 * Przypadek użycia „złóż zamówienie” (warstwa aplikacji): kolejność kroków i zakres transakcji, bez reguł
 * i obliczeń dziedziny. Każdy kanał (HTTP, import) woła ten sam przypadek użycia.
 *
 * <p>Kolejność kroków: reguły dziedziny, zapis przez repozytorium, wynik dla kanału - w jednej transakcji.
 */
public class PlaceOrderUseCase {
    private final OrderRepository orders;
    private final Transactions transactions;

    public PlaceOrderUseCase(OrderRepository orders, Transactions transactions) {
        this.orders = orders;
        this.transactions = transactions;
    }

    /** Zgłasza {@code OrderRejected} z dziedziny, gdy zamówienie łamie regułę. */
    public PlacedOrder place(String customerId, List<OrderLine> lines) {
        return transactions.inTransaction(() -> {
            Order order = Order.place(orders.nextId(), customerId, lines);
            orders.save(order);
            return new PlacedOrder(order.id(), order.total());
        });
    }
}
