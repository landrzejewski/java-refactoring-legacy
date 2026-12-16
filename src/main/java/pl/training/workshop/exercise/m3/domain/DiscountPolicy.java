package pl.training.workshop.exercise.m3.domain;

import java.math.BigDecimal;
import java.util.Map;

public interface DiscountPolicy {
    int priority();

    boolean supports(Map<String, Object> context);

    BigDecimal apply(Map<String, Object> context, BigDecimal price);
}
