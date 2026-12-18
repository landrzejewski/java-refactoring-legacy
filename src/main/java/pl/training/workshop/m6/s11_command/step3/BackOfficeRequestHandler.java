package pl.training.workshop.m6.s11_command.step3;

import java.util.Map;

import pl.training.workshop.m6.s11_command.BackOffice;
import pl.training.workshop.m6.s11_command.Invoices;
import pl.training.workshop.m6.s11_command.Orders;
import pl.training.workshop.m6.s11_command.Payments;

/**
 * Krok 3: polecenia zarejestrowane w mapie pod nazwami żądań. Konstruktor jest Klientem (Client) wzorca:
 * tworzy polecenia i przekazuje je Wywołującemu.
 *
 * <p>Gałęzie warunku sięgają już do mapy, ale sam warunek z {@code equalsIgnoreCase} jeszcze zostaje -
 * zastąpienie go wyszukaniem to osobny krok, z własnymi pułapkami.
 */
public class BackOfficeRequestHandler implements BackOffice {
    private final Map<String, Action> actions;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public BackOfficeRequestHandler(Orders orders, Payments payments, Invoices invoices) {
        this.actions = Map.of(
                "CREATE_ORDER", new CreateOrder(orders),
                "CANCEL_ORDER", new CancelOrder(orders, payments),
                "ISSUE_INVOICE", new IssueInvoice(orders, invoices));
    }

    @Override
    public String handle(String action, Map<String, String> params) {
        if ("CREATE_ORDER".equalsIgnoreCase(action)) {
            return actions.get("CREATE_ORDER").execute(params);
        } else if ("CANCEL_ORDER".equalsIgnoreCase(action)) {
            return actions.get("CANCEL_ORDER").execute(params);
        } else if ("ISSUE_INVOICE".equalsIgnoreCase(action)) {
            return actions.get("ISSUE_INVOICE").execute(params);
        }
        return "unknown action: " + action;
    }
}
