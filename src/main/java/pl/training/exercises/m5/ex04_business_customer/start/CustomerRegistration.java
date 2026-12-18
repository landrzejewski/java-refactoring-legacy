package pl.training.exercises.m5.ex04_business_customer.start;

import java.math.BigDecimal;

import pl.training.exercises.m5.ex04_business_customer.CustomerInfo;
import pl.training.exercises.m5.ex04_business_customer.CustomerRegistrationOperations;

/** Formularz rejestracji: klient konstruktora {@code Customer}. */
public class CustomerRegistration implements CustomerRegistrationOperations {

    @Override
    public CustomerInfo register(String name, boolean business, String taxId, BigDecimal creditLimit) {
        return new Customer(name, business, taxId, creditLimit);
    }
}
