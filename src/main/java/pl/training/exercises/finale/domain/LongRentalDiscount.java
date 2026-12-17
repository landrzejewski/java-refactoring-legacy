package pl.training.exercises.finale.domain;

import java.math.BigDecimal;
import java.util.Map;

public final class LongRentalDiscount implements DiscountPolicy {
    @Override
    public int priority() {
        return 100;
    }

    @Override
    public boolean supports(Map<String, Object> context) {
        return (int) context.get("days") >= 7;
    }

    @Override
    public BigDecimal apply(Map<String, Object> context, BigDecimal price) {
        return price.multiply(new BigDecimal("0.90"));
    }
}
