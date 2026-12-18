package pl.training.workshop.m6.s11_command.start;

import java.util.Map;

import pl.training.workshop.m6.s11_command.BackOffice;
import pl.training.workshop.m6.s11_command.Invoices;
import pl.training.workshop.m6.s11_command.Orders;
import pl.training.workshop.m6.s11_command.Payments;

/**
 * Start: dyspozytor warunkowy (conditional dispatcher, slajd 6.11). Gałęzie zawierają całą obsługę żądań.
 *
 * <p>Metoda rośnie z każdą nową akcją, łączy niezwiązane operacje (zamówienia, zwroty, faktury) i nie pozwala
 * przetestować jednej obsługi w oderwaniu od pozostałych. Nazwy porównuje bez względu na wielkość liter.
 */
public class BackOfficeRequestHandler implements BackOffice {
    private final Orders orders;
    private final Payments payments;
    private final Invoices invoices;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public BackOfficeRequestHandler(Orders orders, Payments payments, Invoices invoices) {
        this.orders = orders;
        this.payments = payments;
        this.invoices = invoices;
    }

    @Override
    public String handle(String action, Map<String, String> params) {
        if ("CREATE_ORDER".equalsIgnoreCase(action)) {
            String customer = params.get("customer");
            String sku = params.get("sku");
            if (customer == null || customer.isBlank()) {
                return "error: customer required";
            }
            if (sku == null || sku.isBlank()) {
                return "error: sku required";
            }
            int quantity = Integer.parseInt(params.getOrDefault("qty", "1"));
            if (quantity <= 0) {
                return "error: quantity must be positive";
            }
            String id = orders.create(customer.trim(), sku.trim(), quantity);
            return "created " + id;
        } else if ("CANCEL_ORDER".equalsIgnoreCase(action)) {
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
        } else if ("ISSUE_INVOICE".equalsIgnoreCase(action)) {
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
        return "unknown action: " + action;
    }
}
