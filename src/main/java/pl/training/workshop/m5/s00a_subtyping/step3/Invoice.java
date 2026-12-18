package pl.training.workshop.m5.s00a_subtyping.step3;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m5.s00a_subtyping.InvoiceOperations;

/** Faktura sprzedaży: pozycje, korekty i znacznik wysłania do klienta. */
public class Invoice implements InvoiceOperations {
    private final String number;
    private final String customerEmail;
    private final InvoiceLines lines;
    private final List<BigDecimal> corrections = new ArrayList<>();
    private boolean sent;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Invoice(String number, String customerEmail, List<BigDecimal> lineAmounts) {
        this.number = number;
        this.customerEmail = customerEmail;
        this.lines = new InvoiceLines(lineAmounts);
    }

    @Override
    public String number() {
        return number;
    }

    public String customerEmail() {
        return customerEmail;
    }

    @Override
    public BigDecimal total() {
        BigDecimal total = lines.total();
        for (BigDecimal correction : corrections) {
            total = total.add(correction);
        }
        return total;
    }

    @Override
    public boolean isSent() {
        return sent;
    }

    public void markSent() {
        if (sent) {
            throw new IllegalStateException("invoice " + number + " already sent");
        }
        sent = true;
    }

    @Override
    public void correct(BigDecimal amount) {
        corrections.add(amount);
    }
}
