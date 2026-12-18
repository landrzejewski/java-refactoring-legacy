package pl.training.exercises.m5.ex04_business_customer;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m5.ex04_business_customer.solution.Checkout;
import pl.training.exercises.m5.ex04_business_customer.solution.Customer;
import pl.training.exercises.m5.ex04_business_customer.solution.CustomerRegistration;

@DisplayName("m5/ex04 solution")
final class SolutionTest extends CustomerContractTest {
    @Override
    protected CustomerRegistrationOperations newRegistration() {
        return new CustomerRegistration();
    }

    @Override
    protected void checkout(CustomerInfo customer, BigDecimal amount, ReceiptPrinter printer) {
        new Checkout(printer).complete((Customer) customer, amount);
    }
}
