package pl.training.workshop.m5.s00b_dispatch_overloading.start;

import java.math.BigDecimal;

import pl.training.workshop.m5.s00b_dispatch_overloading.PaymentInfo;

/** Płatność. Obiekt tej klasy (bez podklasy) to płatność przy odbiorze, czyli pobranie. */
public class Payment implements PaymentInfo {
    private final String id;
    private final BigDecimal amount;

    public Payment(String id, BigDecimal amount) {
        this.id = id;
        this.amount = amount;
    }

    public String id() {
        return id;
    }

    public BigDecimal amount() {
        return amount;
    }

    public String feeDescription() {
        return "opłata za pobranie";
    }
}
