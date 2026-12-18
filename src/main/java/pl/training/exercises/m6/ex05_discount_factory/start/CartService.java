package pl.training.exercises.m6.ex05_discount_factory.start;

import java.math.BigDecimal;

import pl.training.exercises.m6.ex05_discount_factory.Customer;
import pl.training.exercises.m6.ex05_discount_factory.start.discount.CustomerDiscount;
import pl.training.exercises.m6.ex05_discount_factory.start.discount.Discount;
import pl.training.exercises.m6.ex05_discount_factory.start.discount.LoyaltyDiscount;
import pl.training.exercises.m6.ex05_discount_factory.start.discount.NoDiscount;

/** Koszyk. Zna klasy rabatów i regułę wyboru rabatu stałego klienta. */
public class CartService {
    public BigDecimal total(Customer customer, BigDecimal amount, String coupon) {
        BigDecimal afterCoupon = coupon == null ? amount : couponDiscount(coupon).applyTo(amount);
        CustomerDiscount loyalty = customer.completedOrders() >= 10
                ? new LoyaltyDiscount(customer.completedOrders())
                : new NoDiscount();
        return loyalty.applyTo(afterCoupon);
    }

    private Discount couponDiscount(String coupon) {
        return switch (coupon) {
            case "PROC10" -> new Discount(10, true);
            case "MINUS15" -> new Discount(15, false);
            default -> throw new IllegalArgumentException("unknown coupon: " + coupon);
        };
    }
}
