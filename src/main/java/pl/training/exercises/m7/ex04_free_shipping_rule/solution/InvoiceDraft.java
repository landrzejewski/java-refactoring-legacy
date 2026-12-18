package pl.training.exercises.m7.ex04_free_shipping_rule.solution;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m7.ex04_free_shipping_rule.InvoiceView;

/** Projekt faktury po refaktoryzacji. Napis „(gratis)” to prezentacja faktury, nie reguła - zostaje tutaj. */
public class InvoiceDraft implements InvoiceView {
    // NIE łączyć z RETURN_WINDOW_DAYS: inna wiedza (regulamin B2B), ta sama wartość przypadkiem
    private static final int PAYMENT_TERM_DAYS = 14;

    @Override
    public List<String> lines(BigDecimal goodsValue) {
        List<String> lines = new ArrayList<>();
        lines.add("Towar: " + goodsValue.setScale(2));
        if (FreeShipping.isFree(goodsValue)) {
            lines.add("Dostawa: 0.00 (gratis)");
        } else {
            lines.add("Dostawa: " + FreeShipping.costFor(goodsValue));
        }
        return lines;
    }

    @Override
    public LocalDate paymentDue(LocalDate issuedOn) {
        return issuedOn.plusDays(PAYMENT_TERM_DAYS);
    }
}
