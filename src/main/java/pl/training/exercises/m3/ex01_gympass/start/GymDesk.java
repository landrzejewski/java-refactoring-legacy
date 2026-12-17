package pl.training.exercises.m3.ex01_gympass.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

import pl.training.exercises.m3.ex01_gympass.PassDesk;
import pl.training.exercises.m3.ex01_gympass.PassType;
import pl.training.exercises.m3.ex01_gympass.Quote;
import pl.training.exercises.m3.ex01_gympass.start.rules.RuleEngine;
import pl.training.exercises.m3.ex01_gympass.start.rules.StudentDiscountRule;

public class GymDesk implements PassDesk {

    private final RuleEngine rules = new RuleEngine("student-discount;priority=10;percent=20");

    public GymDesk() {
        rules.register(new StudentDiscountRule());
    }

    @Override
    public Quote sell(PassType type, int months, boolean student) {
        if (months < 1 || months > 24) {
            throw new IllegalArgumentException("Nieprawidlowy okres: " + months);
        }
        BigDecimal monthly = switch (type) {
            case OPEN -> new BigDecimal("149.90");
            case OFF_PEAK -> new BigDecimal("99.90");
            case WEEKEND -> new BigDecimal("79.90");
        };
        BigDecimal price = monthly.multiply(BigDecimal.valueOf(months));
        if (months >= 12) {
            price = price.multiply(new BigDecimal("0.85"));
        } else if (months >= 6) {
            price = price.multiply(new BigDecimal("0.95"));
        }
        Map<String, Object> context = new HashMap<>();
        context.put("student", student);
        context.put("months", months);
        price = rules.apply(price, context).setScale(2, RoundingMode.HALF_UP);

        BigDecimal fee = months >= 12 ? new BigDecimal("0.00") : new BigDecimal("49.00");
        return new Quote(price, fee);
    }

    @Override
    public Quote renew(PassType type, int months, boolean student, int daysAfterExpiry) {
        if (months <= 0 || months >= 25) {
            throw new IllegalArgumentException("Nieprawidlowy okres: " + months);
        }
        BigDecimal price;
        if (type == PassType.WEEKEND) {
            price = new BigDecimal("79.90");
        } else if (type == PassType.OFF_PEAK) {
            price = new BigDecimal("99.90");
        } else {
            price = new BigDecimal("149.90");
        }
        price = price.multiply(new BigDecimal(months));
        BigDecimal discountPercent = BigDecimal.ZERO;
        if (months > 11) {
            discountPercent = new BigDecimal("15");
        } else if (months > 5) {
            discountPercent = new BigDecimal("5");
        }
        price = price.subtract(price.multiply(discountPercent).divide(new BigDecimal("100")));
        if (student) {
            price = price.subtract(price.multiply(new BigDecimal("0.20")));
        }
        price = price.setScale(2, RoundingMode.HALF_UP);

        BigDecimal fee = daysAfterExpiry > 30 ? new BigDecimal("49.00") : new BigDecimal("0.00");
        return new Quote(price, fee);
    }
}
