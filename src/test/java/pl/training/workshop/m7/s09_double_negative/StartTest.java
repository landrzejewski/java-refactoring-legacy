package pl.training.workshop.m7.s09_double_negative;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m7.s09_double_negative.start.Coupon;
import pl.training.workshop.m7.s09_double_negative.start.CouponEligibility;
import pl.training.workshop.m7.s09_double_negative.start.Customer;

@DisplayName("m7/s09 start")
final class StartTest extends DoubleNegativeContractTest {
    @Override
    protected CouponCase newCase(String customerId, boolean notActive, Boolean notBlocked, LocalDate validUntil) {
        var customer = new Customer(customerId, notActive, notBlocked);
        var coupon = new Coupon("WIOSNA10", validUntil);
        var rules = new CouponEligibility();
        return new CouponCase(day -> rules.canUse(customer, coupon, day),
                day -> rules.shouldSendExpiryNotice(customer, coupon, day),
                customer::suspend, customer::toLegacyJson);
    }
}
