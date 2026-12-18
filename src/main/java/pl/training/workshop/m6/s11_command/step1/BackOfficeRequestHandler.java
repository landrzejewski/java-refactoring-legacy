package pl.training.workshop.m6.s11_command.step1;

import java.util.Map;

import pl.training.workshop.m6.s11_command.BackOffice;
import pl.training.workshop.m6.s11_command.Invoices;
import pl.training.workshop.m6.s11_command.Orders;
import pl.training.workshop.m6.s11_command.Payments;

/**
 * Krok 1: ciało każdej gałęzi wyodrębnione do osobnej metody (Extract Method, punkt 4.1).
 *
 * <p>Warunek nadal porównuje nazwy przez {@code equalsIgnoreCase}, ale każda gałąź to już jedna linia.
 * Metody mają tę samą sygnaturę, {@code String x(Map<String, String> params)} - to przyszły interfejs polecenia.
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
            return createOrder(params);
        } else if ("CANCEL_ORDER".equalsIgnoreCase(action)) {
            return cancelOrder(params);
        } else if ("ISSUE_INVOICE".equalsIgnoreCase(action)) {
            return issueInvoice(params);
        }
        return "unknown action: " + action;
    }

    private String createOrder(Map<String, String> params) {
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
    }

    private String cancelOrder(Map<String, String> params) {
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

    private String issueInvoice(Map<String, String> params) {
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
