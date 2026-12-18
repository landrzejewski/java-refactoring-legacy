package pl.training.workshop.m6.s10_adapter;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: obciążenie za zamówienie, przez które testy rozmawiają z każdym wariantem.
 * Nie zmieniaj go - refaktoryzacja dzieje się w {@code PaymentService} i nowych klasach wariantów.
 */
public interface OrderPayments {
    /** @return {@code true}, gdy dostawca przyjął płatność; {@code false} przy odmowie (zapisanej w dzienniku). */
    boolean charge(String orderId, BigDecimal amount);
}
