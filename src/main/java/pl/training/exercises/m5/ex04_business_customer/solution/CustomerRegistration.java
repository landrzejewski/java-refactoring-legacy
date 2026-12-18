package pl.training.exercises.m5.ex04_business_customer.solution;

import java.math.BigDecimal;

import pl.training.exercises.m5.ex04_business_customer.CustomerInfo;
import pl.training.exercises.m5.ex04_business_customer.CustomerRegistrationOperations;

/** Formularz rejestracji: tworzy klientów przez metody fabrykujące. */
public class CustomerRegistration implements CustomerRegistrationOperations {

    @Override
    public CustomerInfo register(String name, boolean business, String taxId, BigDecimal creditLimit) {
        if (business) {
            return Customer.business(name, taxId, creditLimit);
        }
        return Customer.individual(name);
    }
}
