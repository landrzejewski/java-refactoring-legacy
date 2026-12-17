package pl.training.exercises.m3.ex01_gympass.start.rules;

import java.math.BigDecimal;
import java.util.Map;

public interface PricingRule {

    String code();

    boolean appliesTo(Map<String, Object> context);

    BigDecimal apply(BigDecimal price, Map<String, String> params);
}
