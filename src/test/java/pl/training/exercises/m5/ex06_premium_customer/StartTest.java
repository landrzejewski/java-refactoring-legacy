package pl.training.exercises.m5.ex06_premium_customer;

import java.util.Properties;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m5.ex06_premium_customer.start.LoyaltyProgram;

@DisplayName("m5/ex06 start")
final class StartTest extends PremiumCustomerContractTest {
    @Override
    protected LoyaltyOperations newProgram(Properties loyaltyRules) {
        return new LoyaltyProgram(loyaltyRules);
    }
}
