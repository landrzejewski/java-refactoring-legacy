package pl.training.workshop.m9.s04_layers.step2.orders.application;

import java.util.List;

import pl.training.workshop.m9.s04_layers.step2.orders.domain.Order;
import pl.training.workshop.m9.s04_layers.step2.orders.domain.OrderLine;
import pl.training.workshop.m9.s04_layers.step2.orders.infrastructure.SqlOrderDao;

/**
 * Przypadek użycia „złóż zamówienie” (warstwa aplikacji): kolejność kroków i zakres transakcji, bez reguł
 * i obliczeń dziedziny. Każdy kanał (HTTP, import) woła ten sam przypadek użycia.
 *
 * <p>Krok 2: przypadek użycia musi jeszcze podać domenie {@link SqlOrderDao}, bo encja sama się zapisuje -
 * test architektury pokazuje to jako dwa naruszenia kierunku zależności.
 */
public class PlaceOrderUseCase {
    private final SqlOrderDao dao;
    private final Transactions transactions;

    public PlaceOrderUseCase(SqlOrderDao dao, Transactions transactions) {
        this.dao = dao;
        this.transactions = transactions;
    }

    /** Zgłasza {@code OrderRejected} z dziedziny, gdy zamówienie łamie regułę. */
    public PlacedOrder place(String customerId, List<OrderLine> lines) {
        return transactions.inTransaction(() -> {
            Order order = Order.place(dao, customerId, lines);
            order.save();
            return new PlacedOrder(order.id(), order.total());
        });
    }
}
