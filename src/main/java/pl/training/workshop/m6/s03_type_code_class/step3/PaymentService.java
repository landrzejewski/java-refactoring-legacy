package pl.training.workshop.m6.s03_type_code_class.step3;

/** Obsługa wpłat. Opłacić można tylko nowe zamówienie, inne zostają bez zmian. */
public class PaymentService {
    public void markPaid(Order order) {
        if (order.status() == OrderStatus.NEW) {
            order.setStatus(OrderStatus.PAID);
        }
    }
}
