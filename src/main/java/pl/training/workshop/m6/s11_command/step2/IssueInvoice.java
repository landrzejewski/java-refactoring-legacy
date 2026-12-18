package pl.training.workshop.m6.s11_command.step2;

import java.util.Map;

import pl.training.workshop.m6.s11_command.Orders;
import pl.training.workshop.m6.s11_command.Invoices;

/**
 * Polecenie konkretne: faktura dla opłaconego albo wysłanego zamówienia.
 * Odbiorcy: {@link Orders}, {@link Invoices}.
 */
final class IssueInvoice implements Action {
    private final Orders orders;
    private final Invoices invoices;

    IssueInvoice(Orders orders, Invoices invoices) {
        this.orders = orders;
        this.invoices = invoices;
    }

    @Override
    public String execute(Map<String, String> params) {
        String id = params.get("orderId");
        String status = orders.status(id);
        if (status == null) {
            return "error: no order " + id;
        }
        if (!status.equals("PAID") && !status.equals("SHIPPED")) {
            return "error: order " + id + " not paid";
        }
        return "invoice " + invoices.issue(id);
    }
}
