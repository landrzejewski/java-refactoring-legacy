package pl.training.workshop.m9.s08_domain_events.step1.orders;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Zdarzenie dziedzinowe: fakt w czasie przeszłym, w języku modułu zamówień. Niesie dane potrzebne odbiorcom,
 * żeby nie musieli dopytywać zamówień. Jest częścią interfejsu modułu - zmienia się je zgodnie wstecz.
 * Nie zawiera decyzji odbiorców (np. liczby punktów) - to byłoby polecenie przebrane za zdarzenie.
 */
public record OrderPaid(String orderId, String customerId, BigDecimal total, Instant paidAt) {
}
