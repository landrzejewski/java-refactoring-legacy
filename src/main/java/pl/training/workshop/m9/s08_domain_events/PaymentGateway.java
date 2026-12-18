package pl.training.workshop.m9.s08_domain_events;

import java.math.BigDecimal;

/** Zewnętrzna bramka płatności - obciążenia nie da się cofnąć wycofaniem transakcji w naszej bazie. */
public interface PaymentGateway {
    void charge(String orderId, BigDecimal amount);
}
