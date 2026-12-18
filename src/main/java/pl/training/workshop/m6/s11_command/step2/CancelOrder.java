package pl.training.workshop.m6.s11_command.step2;

import java.util.Map;

import pl.training.workshop.m6.s11_command.Orders;
import pl.training.workshop.m6.s11_command.Payments;

/**
 * Polecenie konkretne: anulowanie zamówienia. Dla opłaconego najpierw zwrot, potem anulowanie.
 * Odbiorcy: {@link Orders}, {@link Payments}.
 */
final class CancelOrder implements Action {
    private final Orders orders;
    private final Payments payments;

    CancelOrder(Orders orders, Payments payments) {
        this.orders = orders;
        this.payments = payments;
    }

    @Override
    public String execute(Map<String, String> params) {
        String id = params.get("orderId");
        String status = orders.status(id);
        if (status == null) {
            return "error: no order " + id;
        }
        if (status.equals("SHIPPED") || status.equals("CANCELLED")) {
            return "error: cannot cancel " + id + " in state " + status;
        }
        if (status.equals("PAID")) {
            payments.refund(id);
        }
        orders.cancel(id);
        return "cancelled " + id;
    }
}
