package pl.training.exercises.m6.ex05_discount_factory.solution;

import java.math.BigDecimal;

import pl.training.exercises.m6.ex05_discount_factory.Customer;
import pl.training.exercises.m6.ex05_discount_factory.solution.discount.Discount;
import pl.training.exercises.m6.ex05_discount_factory.solution.discount.Discounts;

/** Koszyk. Zna tylko interfejs rabatu klienta i metody tworzące rabatu z kuponu. */
public class CartService {
    public BigDecimal total(Customer customer, BigDecimal amount, String coupon) {
        BigDecimal afterCoupon = coupon == null ? amount : couponDiscount(coupon).applyTo(amount);
        return Discounts.forCustomer(customer).applyTo(afterCoupon);
    }

    private Discount couponDiscount(String coupon) {
        return switch (coupon) {
            case "PROC10" -> Discount.percentage(10);
            case "MINUS15" -> Discount.fixed(15);
            default -> throw new IllegalArgumentException("unknown coupon: " + coupon);
        };
    }
}
