package pl.training.exercises.m7.ex04_free_shipping_rule.start;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m7.ex04_free_shipping_rule.InvoiceView;

/** Projekt faktury. Tu pracujesz. Punkt wejścia: konstruktor bezargumentowy - nie zmieniaj. */
public class InvoiceDraft implements InvoiceView {
    private static final int PAYMENT_TERM_DAYS = 14; // regulamin sprzedaży B2B: 14 dni na zapłatę

    @Override
    public List<String> lines(BigDecimal goodsValue) {
        List<String> lines = new ArrayList<>();
        lines.add("Towar: " + goodsValue.setScale(2));
        if (goodsValue.subtract(new BigDecimal("200")).signum() > 0) {
            lines.add("Dostawa: 0.00 (gratis)");
        } else {
            lines.add("Dostawa: 14.99");
        }
        return lines;
    }

    @Override
    public LocalDate paymentDue(LocalDate issuedOn) {
        return issuedOn.plusDays(PAYMENT_TERM_DAYS);
    }
}
