package pl.training.exercises.m5.ex04_business_customer;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m5.ex04_business_customer.start.Checkout;
import pl.training.exercises.m5.ex04_business_customer.start.Customer;
import pl.training.exercises.m5.ex04_business_customer.start.CustomerRegistration;

@DisplayName("m5/ex04 start")
final class StartTest extends CustomerContractTest {
    @Override
    protected CustomerRegistrationOperations newRegistration() {
        return new CustomerRegistration();
    }

    @Override
    protected void checkout(CustomerInfo customer, BigDecimal amount, ReceiptPrinter printer) {
        new Checkout(printer).complete((Customer) customer, amount);
    }
}
