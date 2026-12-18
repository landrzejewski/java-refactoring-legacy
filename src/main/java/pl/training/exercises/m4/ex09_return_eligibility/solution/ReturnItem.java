package pl.training.exercises.m4.ex09_return_eligibility.solution;

import java.time.LocalDateTime;
import java.time.Period;

/**
 * Rozwiązanie: reguła zwrotu ma nazwę i jedno miejsce. Części warunku zachowały kolejność: sprawdzenie
 * doręczenia chroni obliczenie okresu przed {@code null}.
 */
public class ReturnItem {
    private static final Period RETURN_PERIOD = Period.ofDays(30);

    private final String sku;
    private final LocalDateTime deliveredAt;
    private final boolean hygieneOpened;

    public ReturnItem(String sku, LocalDateTime deliveredAt, boolean hygieneOpened) {
        this.sku = sku;
        this.deliveredAt = deliveredAt;
        this.hygieneOpened = hygieneOpened;
    }

    public String sku() {
        return sku;
    }

    public LocalDateTime deliveredAt() {
        return deliveredAt;
    }

    /** Produkt higieniczny (np. szczoteczka) z otwartym opakowaniem - nie podlega zwrotowi. */
    public boolean isHygieneOpened() {
        return hygieneOpened;
    }

    /** Doręczona, w okresie zwrotu i nie jest otwartym produktem higienicznym. */
    public boolean isReturnable(LocalDateTime now) {
        return isDelivered() && withinReturnPeriod(now) && !hygieneOpened;
    }

    private boolean isDelivered() {
        return deliveredAt != null;
    }

    private boolean withinReturnPeriod(LocalDateTime now) {
        return deliveredAt.plus(RETURN_PERIOD).isAfter(now);
    }
}
