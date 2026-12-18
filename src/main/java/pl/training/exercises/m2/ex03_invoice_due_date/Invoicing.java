package pl.training.exercises.m2.ex03_invoice_due_date;

import java.math.BigDecimal;

/** Kontrakt ćwiczenia: publiczny punkt wejścia start i solution. Nie zmieniaj. */
public interface Invoicing {
    Invoice issue(String orderId, BigDecimal amount, boolean businessCustomer);
}
