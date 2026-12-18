package pl.training.exercises.m3.ex04_returns_use_case.solution.core;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Przypadek użycia „zgłoś zwrot”: reguła zwrotu pieniędzy i kolejność kroków. Zależy tylko od portów. */
public class RequestReturn {
    private static final BigDecimal OPENED_PACKAGE_FACTOR = new BigDecimal("0.90");

    public record Result(String returnId, BigDecimal refund, String pickup) {
    }

    private final ReturnRepository returns;
    private final CourierPickup courier;

    public RequestReturn(ReturnRepository returns, CourierPickup courier) {
        this.returns = returns;
        this.courier = courier;
    }

    public Result request(String orderId, BigDecimal price, int quantity, boolean opened, String address) {
        BigDecimal refund = price.multiply(BigDecimal.valueOf(quantity));
        if (opened) {
            refund = refund.multiply(OPENED_PACKAGE_FACTOR);
        }
        refund = refund.setScale(2, RoundingMode.HALF_UP);
        String returnId = "R" + returns.save(orderId, refund);
        return new Result(returnId, refund, courier.schedule(address, returnId));
    }
}
