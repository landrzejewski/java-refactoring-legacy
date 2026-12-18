package pl.training.workshop.m5.s00b_dispatch_overloading.step2;

import java.math.BigDecimal;

/** Płatność BLIK. */
public class BlikPayment extends Payment {
    private static final BigDecimal BLIK_FEE = new BigDecimal("0.50");

    public BlikPayment(String id, BigDecimal amount) {
        super(id, amount);
    }

    // z @Override literówka feeDescripton() przestała się kompilować; poprawiona nazwa naprawdę nadpisuje
    @Override
    public String feeDescription() {
        return "opłata BLIK";
    }

    @Override
    public BigDecimal fee() {
        return BLIK_FEE;
    }
}
