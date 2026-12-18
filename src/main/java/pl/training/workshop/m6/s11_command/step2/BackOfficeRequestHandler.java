package pl.training.workshop.m6.s11_command.step2;

import java.util.Map;

import pl.training.workshop.m6.s11_command.BackOffice;
import pl.training.workshop.m6.s11_command.Invoices;
import pl.training.workshop.m6.s11_command.Orders;
import pl.training.workshop.m6.s11_command.Payments;

/**
 * Krok 2: metody gałęzi przeniesione do klas poleceń o wspólnym interfejsie {@link Action}.
 *
 * <p>Ten obiekt jest teraz Wywołującym (Invoker): uruchamia polecenie, nie wiedząc, co ono robi.
 * Warunek wyboru jeszcze zostaje.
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
            return new CreateOrder(orders).execute(params);
        } else if ("CANCEL_ORDER".equalsIgnoreCase(action)) {
            return new CancelOrder(orders, payments).execute(params);
        } else if ("ISSUE_INVOICE".equalsIgnoreCase(action)) {
            return new IssueInvoice(orders, invoices).execute(params);
        }
        return "unknown action: " + action;
    }
}
