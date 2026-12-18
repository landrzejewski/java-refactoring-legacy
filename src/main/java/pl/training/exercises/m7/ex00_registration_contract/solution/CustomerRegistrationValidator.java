package pl.training.exercises.m7.ex00_registration_contract.solution;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m7.ex00_registration_contract.Registration;
import pl.training.exercises.m7.ex00_registration_contract.RegistrationValidation;

/**
 * Rozwiązanie: tylko Rename i Extract Method. Kolejność reguł, pętla kopiująca, brak sprawdzeń na wejściu
 * i arytmetyka w {@code double} zostały takie jak w start, bo każda z tych cech należy do kontraktu.
 */
public class CustomerRegistrationValidator implements RegistrationValidation {
    private static final double WELCOME_BONUS_RATE = 0.05;
    private static final int ADULT_AGE = 18;

    public CustomerRegistrationValidator() {
    }

    // kolejność jest częścią kontraktu: przy kilku naruszeniach klient widzi komunikat o e-mailu
    @Override
    public void validate(Registration registration) {
        requireValidEmail(registration.email());
        requireAdult(registration.age());
        requireValidPhoneIfGiven(registration.phone());
    }

    private static void requireValidEmail(String email) {
        int at = email == null ? -1 : email.indexOf('@');
        if (at < 1 || email.indexOf('.', at) < 0) {
            throw new IllegalArgumentException("email is invalid: " + email);
        }
    }

    private static void requireAdult(int age) {
        if (age < ADULT_AGE) {
            throw new IllegalArgumentException("customer must be at least 18");
        }
    }

    // telefon jest opcjonalny: brak numeru to poprawny formularz, nie błąd argumentu
    private static void requireValidPhoneIfGiven(String phone) {
        if (phone == null) {
            return;
        }
        String digits = phone.replace(" ", "");
        if (digits.length() != 9 || !digits.chars().allMatch(Character::isDigit)) {
            throw new IllegalArgumentException("phone is invalid: " + phone);
        }
    }

    // pętla zostaje: List.copyOf rzuciłby NPE na pustym polu i zwrócił listę, do której nie da się dopisać TERMS
    @Override
    public List<String> consentsOf(Registration registration) {
        List<String> consents = new ArrayList<>();
        for (String consent : registration.consents()) {
            if (consent != null) {
                consents.add(consent);
            }
        }
        return consents;
    }

    // double zostaje: BigDecimal z HALF_UP zmieniłby część premii o grosz (np. 20,70 zł -> 1,04 zamiast 1,03)
    @Override
    public double welcomeBonus(Registration registration) {
        double bonus = registration.walletTopUp() * WELCOME_BONUS_RATE;
        return Math.round(bonus * 100) / 100.0;
    }
}
