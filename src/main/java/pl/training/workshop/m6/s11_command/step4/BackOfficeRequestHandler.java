package pl.training.workshop.m6.s11_command.step4;

import java.util.Locale;
import java.util.Map;

import pl.training.workshop.m6.s11_command.BackOffice;
import pl.training.workshop.m6.s11_command.Invoices;
import pl.training.workshop.m6.s11_command.Orders;
import pl.training.workshop.m6.s11_command.Payments;

/**
 * Krok 4: warunek zastąpiony wyszukaniem w mapie, z zachowaną odpowiedzią dla nieznanej nazwy.
 *
 * <p>Mapa wiernie zastępuje warunek, bo każdy warunek porównywał nazwę z jedną stałą, a nazwy się nie
 * powtarzały (slajd „Granice zastosowania mapy poleceń”). Dwie rzeczy odtwarzają stare {@code equalsIgnoreCase}:
 * <ul>
 *   <li>normalizacja klucza {@code toUpperCase(Locale.ROOT)} - bez {@code Locale.ROOT} w tureckich ustawieniach
 *       regionalnych {@code "issue_invoice"} staje się {@code "İSSUE_İNVOİCE"} i nie zostanie znalezione;</li>
 *   <li>jawna obsługa {@code null} - {@code Map.of(...).get(null)} rzuca {@link NullPointerException},
 *       a stary kod odpowiadał {@code "unknown action: null"}.</li>
 * </ul>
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
    public String handle(String name, Map<String, String> params) {
        Action action = name == null ? null : actions.get(name.toUpperCase(Locale.ROOT));
        return action == null ? "unknown action: " + name : action.execute(params);
    }
}
