package pl.training.workshop.m5.s01_pull_up.step1;

import java.time.Instant;

import pl.training.workshop.m5.s01_pull_up.PaymentView;

/** Klasa bazowa płatności. Prawie pusta: każda podklasa ma własną kwotę, własne {@code describe()} i {@code total()}. */
public abstract class Payment implements PaymentView {
    protected Instant createdAt;

    @Override
    public Instant createdAt() {
        return createdAt;
    }
}
