package pl.training.exercises.m5.ex04_business_customer;

import java.math.BigDecimal;

/**
 * Kontrakt ćwiczenia: formularz rejestracji klienta. Implementuje go klasa {@code CustomerRegistration}
 * (konstruktor bezparametrowy - nie zmieniaj go). Dla osoby prywatnej formularz przekazuje {@code null}
 * jako NIP i limit kredytu.
 */
public interface CustomerRegistrationOperations {
    CustomerInfo register(String name, boolean business, String taxId, BigDecimal creditLimit);
}
