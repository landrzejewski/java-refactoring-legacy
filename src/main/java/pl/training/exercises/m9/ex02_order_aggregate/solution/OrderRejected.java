package pl.training.exercises.m9.ex02_order_aggregate.solution;

/** Agregat odmawia operacji, która złamałaby jego regułę. Komunikat trafia do klienta. */
public class OrderRejected extends RuntimeException {

    public OrderRejected(String message) {
        super(message);
    }
}
