package pl.training.exercises.m9.ex09_notifications_module.solution.orders;

/** Zdarzenie modułu zamówień: paczka wyjechała z podanym przewoźnikiem. */
public record OrderShipped(String orderId, String customerId, String carrier) {
}
