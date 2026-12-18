package pl.training.workshop.m5.s00b_dispatch_overloading.step1;

import java.math.BigDecimal;

/** Płatność BLIK. */
public class BlikPayment extends Payment {
    public BlikPayment(String id, BigDecimal amount) {
        super(id, amount);
    }

    // z @Override literówka feeDescripton() przestała się kompilować; poprawiona nazwa naprawdę nadpisuje
    @Override
    public String feeDescription() {
        return "opłata BLIK";
    }
}
