package pl.training.exercises.m7.ex00_registration_contract.start;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m7.ex00_registration_contract.Registration;
import pl.training.exercises.m7.ex00_registration_contract.RegistrationValidation;

/**
 * Walidator rejestracji klienta. Tu pracujesz: najpierw upewnij się, że kontrakt w testach łapie każdą
 * z czterech „kosmetycznych” zmian, potem porządkuj nazwy i wyodrębniaj metody.
 * Nie zmieniaj tylko sygnatury konstruktora - używają go testy.
 */
public class CustomerRegistrationValidator implements RegistrationValidation {

    public CustomerRegistrationValidator() {
    }

    @Override
    public void validate(Registration r) {
        String e = r.email();
        int a = e == null ? -1 : e.indexOf('@');
        if (a < 1 || e.indexOf('.', a) < 0) {
            throw new IllegalArgumentException("email is invalid: " + e);
        }
        if (r.age() < 18) {
            throw new IllegalArgumentException("customer must be at least 18");
        }
        String p = r.phone();
        if (p != null) {
            String d = p.replace(" ", "");
            if (d.length() != 9 || !d.chars().allMatch(Character::isDigit)) {
                throw new IllegalArgumentException("phone is invalid: " + p);
            }
        }
    }

    @Override
    public List<String> consentsOf(Registration r) {
        List<String> x = new ArrayList<>();
        for (String c : r.consents()) {
            if (c != null) {
                x.add(c);
            }
        }
        return x;
    }

    @Override
    public double welcomeBonus(Registration r) {
        double b = r.walletTopUp() * 0.05;
        return Math.round(b * 100) / 100.0;
    }
}
