package pl.training.exercises.m3.ex01_gympass.start.rules;

import java.math.BigDecimal;
import java.util.Map;

public class StudentDiscountRule implements PricingRule {

    @Override
    public String code() {
        return "student-discount";
    }

    @Override
    public boolean appliesTo(Map<String, Object> context) {
        return Boolean.TRUE.equals(context.get("student"));
    }

    @Override
    public BigDecimal apply(BigDecimal price, Map<String, String> params) {
        BigDecimal percent = new BigDecimal(params.getOrDefault("percent", "0"));
        return price.subtract(price.multiply(percent).divide(new BigDecimal("100")));
    }
}
