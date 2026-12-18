package pl.training.workshop.m6.s10_adapter;

import java.math.BigDecimal;

/** Żądanie obciążenia w SDK PayApi (pojęcia dostawcy). */
public record ChargeRequest(BigDecimal amount, String currency, String reference) {
}
