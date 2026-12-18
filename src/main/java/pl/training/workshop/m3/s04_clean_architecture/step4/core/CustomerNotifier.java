package pl.training.workshop.m3.s04_clean_architecture.step4.core;

import java.math.BigDecimal;

/** Port wyjściowy: „powiadom klienta o zamówieniu”. Treść wiadomości to szczegół adaptera. */
public interface CustomerNotifier {
    void orderPlaced(String email, long orderId, BigDecimal total);
}
