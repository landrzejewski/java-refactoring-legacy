package pl.training.workshop.m2.s01_observable_behavior;

import java.math.BigDecimal;

/** Bramka kart płatniczych. Odmowa kończy się {@link PaymentDeclinedException}. Nie zmieniaj. */
public interface PaymentGateway {
    void charge(String orderId, BigDecimal amount);
}
