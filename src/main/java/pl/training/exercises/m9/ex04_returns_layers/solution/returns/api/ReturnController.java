package pl.training.exercises.m9.ex04_returns_layers.solution.returns.api;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.exercises.m9.ex04_returns_layers.HttpResponse;
import pl.training.exercises.m9.ex04_returns_layers.solution.returns.application.AcceptedReturn;
import pl.training.exercises.m9.ex04_returns_layers.solution.returns.application.RequestReturnUseCase;
import pl.training.exercises.m9.ex04_returns_layers.solution.returns.domain.Reason;
import pl.training.exercises.m9.ex04_returns_layers.solution.returns.domain.ReturnRejected;

/**
 * Warstwa API: format formularza (liczby i nazwy powodów jako tekst) i tłumaczenie wyniku na HTTP.
 * Błędy formatu zgłasza przed regułami dziedziny - tak jak dawny kontroler.
 */
public class ReturnController {
    private final RequestReturnUseCase requestReturn;

    public ReturnController(RequestReturnUseCase requestReturn) {
        this.requestReturn = requestReturn;
    }

    public HttpResponse handle(Map<String, String> form) {
        String paidText = form.getOrDefault("paid", "");
        String daysText = form.getOrDefault("days", "");
        String reasonText = form.getOrDefault("reason", "");
        if (!paidText.matches("\\d+(\\.\\d+)?")) {
            return new HttpResponse(400, "bad paid: " + paidText);
        }
        if (!daysText.matches("\\d+")) {
            return new HttpResponse(400, "bad days: " + daysText);
        }
        if (!reasonText.equals("DAMAGED") && !reasonText.equals("CHANGED_MIND")) {
            return new HttpResponse(400, "bad reason: " + reasonText);
        }
        try {
            AcceptedReturn accepted = requestReturn.request(form.get("order"), new BigDecimal(paidText),
                    Integer.parseInt(daysText), Reason.valueOf(reasonText));
            return new HttpResponse(201, "accepted " + accepted.id() + " refund=" + accepted.refund());
        } catch (ReturnRejected e) {
            return new HttpResponse(400, e.getMessage());
        }
    }
}
