package pl.training.exercises.m6.ex02_orders.solution;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m6.ex02_orders.OrderData;
import pl.training.exercises.m6.ex02_orders.OrderStatus;
import pl.training.exercises.m6.ex02_orders.ShopOrder;

public class Order implements ShopOrder {

    private final OrderData data;
    private final List<OrderListener> listeners = new ArrayList<>();
    private State state = NewOrder.INSTANCE;
    private String trackingNumber;

    Order(OrderData data) {
        this.data = data;
    }

    void subscribe(OrderListener listener) {
        listeners.add(listener);
    }

    @Override
    public OrderStatus status() {
        return state.status();
    }

    @Override
    public void pay() {
        state.pay(this);
    }

    @Override
    public void ship(String trackingNumber) {
        state.ship(this, trackingNumber);
    }

    @Override
    public void deliver() {
        state.deliver(this);
    }

    @Override
    public void cancel() {
        state.cancel(this);
    }

    @Override
    public void returnGoods() {
        state.returnGoods(this);
    }

    private void moveTo(State next) {
        StatusChange change = new StatusChange(data, state.status(), next.status(), trackingNumber);
        state = next;
        for (OrderListener listener : listeners) {
            listener.onStatusChanged(change);
        }
    }

    private IllegalStateException notAllowed(String action) {
        return new IllegalStateException("Zamowienie " + data.number() + ": nie mozna " + action + " w stanie " + status());
    }

    /** Tabela przejść: każda operacja, której stan nie nadpisuje, jest niedozwolona. */
    private sealed interface State permits NewOrder, PaidOrder, ShippedOrder, DeliveredOrder, ClosedOrder {

        OrderStatus status();

        default void pay(Order order) {
            throw order.notAllowed("oplacic");
        }

        default void ship(Order order, String trackingNumber) {
            throw order.notAllowed("wyslac");
        }

        default void deliver(Order order) {
            throw order.notAllowed("dostarczyc");
        }

        default void cancel(Order order) {
            throw order.notAllowed("anulowac");
        }

        default void returnGoods(Order order) {
            throw order.notAllowed("zwrocic");
        }
    }

    private enum NewOrder implements State {
        INSTANCE;

        @Override
        public OrderStatus status() {
            return OrderStatus.NEW;
        }

        @Override
        public void pay(Order order) {
            order.moveTo(PaidOrder.INSTANCE);
        }

        @Override
        public void cancel(Order order) {
            order.moveTo(ClosedOrder.CANCELLED);
        }
    }

    private enum PaidOrder implements State {
        INSTANCE;

        @Override
        public OrderStatus status() {
            return OrderStatus.PAID;
        }

        @Override
        public void ship(Order order, String trackingNumber) {
            if (trackingNumber == null || trackingNumber.isBlank()) {
                throw new IllegalArgumentException("Brak numeru przesylki");
            }
            order.trackingNumber = trackingNumber;
            order.moveTo(ShippedOrder.INSTANCE);
        }

        @Override
        public void cancel(Order order) {
            order.moveTo(ClosedOrder.CANCELLED);
        }
    }

    private enum ShippedOrder implements State {
        INSTANCE;

        @Override
        public OrderStatus status() {
            return OrderStatus.SHIPPED;
        }

        @Override
        public void deliver(Order order) {
            order.moveTo(DeliveredOrder.INSTANCE);
        }
    }

    private enum DeliveredOrder implements State {
        INSTANCE;

        @Override
        public OrderStatus status() {
            return OrderStatus.DELIVERED;
        }

        @Override
        public void deliver(Order order) {
            // kurier potwierdza doręczenie ponownie: ignorujemy, bez powiadomień
        }

        @Override
        public void returnGoods(Order order) {
            order.moveTo(ClosedOrder.RETURNED);
        }
    }

    private enum ClosedOrder implements State {
        CANCELLED(OrderStatus.CANCELLED), RETURNED(OrderStatus.RETURNED);

        private final OrderStatus status;

        ClosedOrder(OrderStatus status) {
            this.status = status;
        }

        @Override
        public OrderStatus status() {
            return status;
        }
    }
}
