package pl.training.exercises.finale.domain;

import java.math.BigDecimal;
import java.util.Map;

public interface DiscountPolicy {
    int priority();

    boolean supports(Map<String, Object> context);

    BigDecimal apply(Map<String, Object> context, BigDecimal price);
}
