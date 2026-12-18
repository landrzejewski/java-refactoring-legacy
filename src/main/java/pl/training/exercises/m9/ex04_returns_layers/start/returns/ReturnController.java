package pl.training.exercises.m9.ex04_returns_layers.start.returns;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

import pl.training.exercises.m9.ex04_returns_layers.HttpResponse;

/**
 * Kontroler HTTP zwrotów, który robi wszystko: parsuje formularz, sprawdza termin zwrotu, liczy kwotę
 * i zapisuje. Biuro obsługi klienta chce zgłaszać zwroty z telefonu - te reguły trzeba by powtórzyć.
 */
public class ReturnController {
    private final SqlReturnDao dao;

    public ReturnController(SqlReturnDao dao) {
        this.dao = dao;
    }

    public HttpResponse handle(Map<String, String> form) {
        // parsowanie formularza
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
        BigDecimal paid = new BigDecimal(paidText);
        int days = Integer.parseInt(daysText);
        // reguły zwrotu
        String order = form.get("order");
        if (order == null || order.isBlank()) {
            return new HttpResponse(400, "missing order");
        }
        if (days > 30) {
            return new HttpResponse(400, "return period expired");
        }
        BigDecimal refund = paid;
        if (reasonText.equals("CHANGED_MIND") && days > 14) {
            // po 14 dniach: połowa zapłaconej kwoty minus 10 zł opłaty, nie mniej niż zero
            refund = paid.divide(new BigDecimal("2"), 2, RoundingMode.HALF_UP).subtract(new BigDecimal("10.00"));
            if (refund.signum() < 0) {
                refund = new BigDecimal("0.00");
            }
        }
        // zapis
        ReturnRequest request = new ReturnRequest(dao);
        request.setOrderId(order);
        request.setRefund(refund);
        request.save();
        return new HttpResponse(201, "accepted " + request.getId() + " refund=" + refund);
    }
}
