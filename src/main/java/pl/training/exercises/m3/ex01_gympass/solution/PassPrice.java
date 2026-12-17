package pl.training.exercises.m3.ex01_gympass.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.exercises.m3.ex01_gympass.PassType;

/** Jedyne źródło wiedzy o cenie karnetu. Korzystają z niego sprzedaż i przedłużenie. */
final class PassPrice {

    private static final int MIN_MONTHS = 1;
    private static final int MAX_MONTHS = 24;
    private static final int LONG_COMMITMENT_MONTHS = 12;
    private static final int MEDIUM_COMMITMENT_MONTHS = 6;
    private static final BigDecimal LONG_COMMITMENT_DISCOUNT = new BigDecimal("0.15");
    private static final BigDecimal MEDIUM_COMMITMENT_DISCOUNT = new BigDecimal("0.05");
    private static final BigDecimal STUDENT_DISCOUNT = new BigDecimal("0.20");

    private PassPrice() {
    }

    static BigDecimal of(PassType type, int months, boolean student) {
        if (months < MIN_MONTHS || months > MAX_MONTHS) {
            throw new IllegalArgumentException("Nieprawidlowy okres: " + months);
        }
        BigDecimal price = discounted(monthlyPrice(type).multiply(BigDecimal.valueOf(months)), commitmentDiscount(months));
        if (student) {
            price = discounted(price, STUDENT_DISCOUNT);
        }
        return price.setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal monthlyPrice(PassType type) {
        return switch (type) {
            case OPEN -> new BigDecimal("149.90");
            case OFF_PEAK -> new BigDecimal("99.90");
            case WEEKEND -> new BigDecimal("79.90");
        };
    }

    private static BigDecimal commitmentDiscount(int months) {
        if (months >= LONG_COMMITMENT_MONTHS) {
            return LONG_COMMITMENT_DISCOUNT;
        }
        if (months >= MEDIUM_COMMITMENT_MONTHS) {
            return MEDIUM_COMMITMENT_DISCOUNT;
        }
        return BigDecimal.ZERO;
    }

    private static BigDecimal discounted(BigDecimal price, BigDecimal discount) {
        return price.multiply(BigDecimal.ONE.subtract(discount));
    }
}
