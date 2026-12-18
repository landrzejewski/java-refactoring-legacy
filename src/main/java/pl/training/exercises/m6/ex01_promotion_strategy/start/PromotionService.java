package pl.training.exercises.m6.ex01_promotion_strategy.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.exercises.m6.ex01_promotion_strategy.Order;
import pl.training.exercises.m6.ex01_promotion_strategy.Promotions;

/**
 * Rabaty kampanii marketingowych. Każda kampania to gałąź warunku, a stałe wszystkich kampanii leżą razem.
 * Tu pracujesz. Nie zmieniaj tylko sygnatury konstruktora - używają go testy.
 */
public class PromotionService implements Promotions {
    private static final BigDecimal BLACK_FRIDAY_RATE = new BigDecimal("0.20");
    private static final BigDecimal BLACK_FRIDAY_CAP = new BigDecimal("200.00");
    private static final BigDecimal NEWSLETTER_MINIMUM = new BigDecimal("100.00");
    private static final BigDecimal NEWSLETTER_AMOUNT = new BigDecimal("15.00");
    private static final BigDecimal FIRST_ORDER_RATE = new BigDecimal("0.10");

    public PromotionService() {
    }

    @Override
    public BigDecimal discount(Order order, String campaignCode) {
        if (campaignCode == null || campaignCode.isBlank()) {
            return BigDecimal.ZERO;
        }
        if (campaignCode.equals("BLACK_FRIDAY")) {
            BigDecimal discount = order.total().multiply(BLACK_FRIDAY_RATE).setScale(2, RoundingMode.HALF_UP);
            return discount.min(BLACK_FRIDAY_CAP);
        } else if (campaignCode.equals("NEWSLETTER")) {
            return order.total().compareTo(NEWSLETTER_MINIMUM) >= 0 ? NEWSLETTER_AMOUNT : BigDecimal.ZERO;
        } else if (campaignCode.equals("FIRST_ORDER")) {
            if (order.previousOrders() == 0) {
                return order.total().multiply(FIRST_ORDER_RATE).setScale(2, RoundingMode.HALF_UP);
            }
            return BigDecimal.ZERO;
        }
        throw new IllegalArgumentException("unknown campaign: " + campaignCode);
    }

    @Override
    public BigDecimal amountDue(Order order, String campaignCode) {
        return order.total().subtract(discount(order, campaignCode));
    }
}
