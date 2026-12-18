package pl.training.exercises.m9.ex04_returns_layers.solution.returns.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Zgłoszenie zwrotu z regułami, które obowiązywałyby także w sklepie prowadzącym ewidencję na papierze:
 * termin 30 dni, pełny zwrot do 14 dni albo za uszkodzony towar, później połowa minus opłata.
 * Nie zna bazy ani HTTP, więc testuje się je bez infrastruktury.
 */
public final class ReturnRequest {
    private static final int RETURN_PERIOD_DAYS = 30;
    private static final int FULL_REFUND_DAYS = 14;
    private static final BigDecimal FEE = new BigDecimal("10.00");

    private final String id;
    private final String orderId;
    private final BigDecimal refund;

    private ReturnRequest(String id, String orderId, BigDecimal refund) {
        this.id = id;
        this.orderId = orderId;
        this.refund = refund;
    }

    /** Sprawdza reguły w kolejności: numer zamówienia, termin; zgłasza {@link ReturnRejected}. */
    public static ReturnRequest request(String id, String orderId, BigDecimal paid, int daysSinceDelivery,
                                        Reason reason) {
        if (orderId == null || orderId.isBlank()) {
            throw new ReturnRejected("missing order");
        }
        if (daysSinceDelivery > RETURN_PERIOD_DAYS) {
            throw new ReturnRejected("return period expired");
        }
        return new ReturnRequest(id, orderId, refundFor(paid, daysSinceDelivery, reason));
    }

    private static BigDecimal refundFor(BigDecimal paid, int daysSinceDelivery, Reason reason) {
        if (reason == Reason.DAMAGED || daysSinceDelivery <= FULL_REFUND_DAYS) {
            return paid;
        }
        BigDecimal refund = paid.divide(new BigDecimal("2"), 2, RoundingMode.HALF_UP).subtract(FEE);
        return refund.signum() < 0 ? new BigDecimal("0.00") : refund;
    }

    public String id() {
        return id;
    }

    public String orderId() {
        return orderId;
    }

    public BigDecimal refund() {
        return refund;
    }
}
