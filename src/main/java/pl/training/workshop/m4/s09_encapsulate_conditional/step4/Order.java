package pl.training.workshop.m4.s09_encapsulate_conditional.step4;

import java.time.LocalDateTime;
import java.time.Period;

import pl.training.workshop.m4.s09_encapsulate_conditional.Status;

/**
 * Krok 4: druga reguła - zwrot bez anulowania - też ma nazwę i miejsce w zamówieniu: {@code isRefundable}.
 *
 * <p>Próba zastąpienia warunku z {@code RefundPolicy} wywołaniem {@code isCancellable} nie przeszła testu
 * granicy: dokładnie 14 dni po płatności zwrot jest dozwolony, a anulowanie nie. To dwie reguły, które
 * dziś różnią się jedną chwilą, więc mają dwie nazwy i dwie stałe okresu (punkt 4.10).
 */
public class Order {
    private static final Period CANCELLATION_PERIOD = Period.ofDays(14);
    private static final Period REFUND_PERIOD = Period.ofDays(14);

    private final String id;
    private Status status;
    private final LocalDateTime paidAt;
    private final LocalDateTime shippedAt;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Order(String id, Status status, LocalDateTime paidAt, LocalDateTime shippedAt) {
        this.id = id;
        this.status = status;
        this.paidAt = paidAt;
        this.shippedAt = shippedAt;
    }

    public String id() {
        return id;
    }

    public Status status() {
        return status;
    }

    public LocalDateTime paidAt() {
        return paidAt;
    }

    public LocalDateTime shippedAt() {
        return shippedAt;
    }

    /** Czy klient może anulować zamówienie: opłacone, niewysłane, przed upływem okresu anulowania. */
    public boolean isCancellable(LocalDateTime now) {
        return status == Status.PAID && shippedAt == null && withinCancellationPeriod(now);
    }

    private boolean withinCancellationPeriod(LocalDateTime now) {
        return paidAt.plus(CANCELLATION_PERIOD).isAfter(now);
    }

    /** Czy można zwrócić pieniądze bez anulowania: opłacone, niewysłane, najpóźniej w ostatniej chwili okresu. */
    public boolean isRefundable(LocalDateTime now) {
        return status == Status.PAID && shippedAt == null && !paidAt.plus(REFUND_PERIOD).isBefore(now);
    }

    public void markCancelled() {
        status = Status.CANCELLED;
    }
}
