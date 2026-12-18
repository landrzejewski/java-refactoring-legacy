package pl.training.workshop.m9.s02_anemic_model.step5;

/** Płatność i anulowanie. Od kroku 4 usługa tylko mówi zamówieniu, co ma zrobić - reguły są w {@link Order}. */
public class OrderService {

    public void pay(Order order) {
        order.markPaid();
    }

    public void cancel(Order order) {
        order.cancel();
    }
}
