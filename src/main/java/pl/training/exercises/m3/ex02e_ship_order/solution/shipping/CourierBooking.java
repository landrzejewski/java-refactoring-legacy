package pl.training.exercises.m3.ex02e_ship_order.solution.shipping;

/** Port należący do reguł wysyłki: czego reguły potrzebują od kuriera. Implementuje go moduł {@code courier}. */
public interface CourierBooking {
    Booking book(String orderId, String address);
}
