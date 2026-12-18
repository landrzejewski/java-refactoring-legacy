package pl.training.exercises.m5.ex06_premium_customer;

import java.util.Properties;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m5.ex06_premium_customer.solution.LoyaltyProgram;

@DisplayName("m5/ex06 solution")
final class SolutionTest extends PremiumCustomerContractTest {
    @Override
    protected LoyaltyOperations newProgram(Properties loyaltyRules) {
        return new LoyaltyProgram(loyaltyRules);
    }
}
