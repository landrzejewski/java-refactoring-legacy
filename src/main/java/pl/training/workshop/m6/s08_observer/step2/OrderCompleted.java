package pl.training.workshop.m6.s08_observer.step2;

import java.math.BigDecimal;

/**
 * Zdarzenie „zamówienie zrealizowane” w modelu wypychania (push): niesie wszystkie dane, których potrzebują
 * odbiorcy. Rekord jest niezmienny, więc łatwo go testować i bezpiecznie przekazywać dalej (slajd 6.8).
 */
public record OrderCompleted(String orderId, String customerId, String customerEmail, String reservationId,
                             BigDecimal total) {
}
