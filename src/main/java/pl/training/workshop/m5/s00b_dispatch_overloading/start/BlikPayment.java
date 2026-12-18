package pl.training.workshop.m5.s00b_dispatch_overloading.start;

import java.math.BigDecimal;

/** Płatność BLIK. */
public class BlikPayment extends Payment {
    public BlikPayment(String id, BigDecimal amount) {
        super(id, amount);
    }

    // miało nadpisać feeDescription() - literówka w nazwie tworzy NOWĄ metodę, której nikt nie woła
    public String feeDescripton() {
        return "opłata BLIK";
    }
}
