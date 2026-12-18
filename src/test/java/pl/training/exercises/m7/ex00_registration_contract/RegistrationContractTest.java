package pl.training.exercises.m7.ex00_registration_contract;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Kontrakt walidatora rejestracji: obserwowalne cechy, na których polegają klienci (prawo Hyruma).
 * Każda z czterech „kosmetycznych” zmian ze slajdu „Zmiany zachowania ukryte w porządkowaniu” ma tu
 * test, który ją łapie - opis w Javadoc testu. Wspólny dla start (Twój kod) i solution.
 */
abstract class RegistrationContractTest {

    protected abstract RegistrationValidation newValidator();

    private final RegistrationValidation validator = newValidator();

    private static Registration form(String email, int age, String phone) {
        return new Registration(email, age, phone, List.of("NEWSLETTER"), 0.0);
    }

    private void assertRejected(Registration registration, String message) {
        var error = assertThrows(IllegalArgumentException.class, () -> validator.validate(registration));
        assertEquals(message, error.getMessage());
    }

    @Nested
    @DisplayName("walidacja")
    class Validation {
        @Test
        @DisplayName("poprawny formularz przechodzi")
        void validFormPasses() {
            assertDoesNotThrow(() -> validator.validate(form("anna@example.com", 30, "600 100 200")));
        }

        /** Łapie: „sprawdzenie argumentów na początku” ({@code requireNonNull(phone)}) - telefon jest opcjonalny. */
        @Test
        @DisplayName("formularz bez telefonu i bez zgód jest poprawny")
        void formWithoutPhoneAndConsentsPasses() {
            assertDoesNotThrow(() -> validator.validate(new Registration("anna@example.com", 30, null, List.of(), 0.0)));
        }

        /** Łapie: zamianę kolejności reguł (wiek przed e-mailem) - inny komunikat dla klienta. */
        @Test
        @DisplayName("formularz łamiący regułę e-maila i wieku dostaje komunikat o e-mailu")
        void brokenEmailAndAgeReportsEmail() {
            assertRejected(form("anna.example.com", 16, null), "email is invalid: anna.example.com");
        }

        @Test
        @DisplayName("granica wieku: 18 lat przechodzi, 17 nie")
        void ageBoundary() {
            assertDoesNotThrow(() -> validator.validate(form("anna@example.com", 18, null)));
            assertRejected(form("anna@example.com", 17, null), "customer must be at least 18");
        }

        @Test
        @DisplayName("brak e-maila to błąd e-maila, nie NullPointerException")
        void missingEmailIsReported() {
            assertRejected(form(null, 30, null), "email is invalid: null");
        }

        @Test
        @DisplayName("telefon podany, ale błędny")
        void invalidPhoneIsReported() {
            assertRejected(form("anna@example.com", 30, "600-100"), "phone is invalid: 600-100");
        }
    }

    @Nested
    @DisplayName("zgody marketingowe")
    class Consents {
        /** Łapie: {@code List.copyOf(consents)} zamiast pętli - NPE na pustym polu formularza. */
        @Test
        @DisplayName("puste pole formularza (null) jest pomijane")
        void nullConsentIsSkipped() {
            var registration = new Registration("anna@example.com", 30, null, Arrays.asList("NEWSLETTER", null, "SMS"), 0);
            assertEquals(List.of("NEWSLETTER", "SMS"), validator.consentsOf(registration));
        }

        /** Łapie: to samo {@code List.copyOf} od drugiej strony - moduł powitalny dopisuje zgodę TERMS. */
        @Test
        @DisplayName("do wyniku można dopisać zgodę TERMS")
        void resultIsModifiable() {
            List<String> consents = validator.consentsOf(form("anna@example.com", 30, null));
            consents.add("TERMS");
            assertEquals(List.of("NEWSLETTER", "TERMS"), consents);
        }

        @Test
        @DisplayName("wynik jest kopią: zmiana formularza nie zmienia wyniku")
        void resultIsACopy() {
            List<String> input = new ArrayList<>(List.of("NEWSLETTER"));
            List<String> consents = validator.consentsOf(new Registration("anna@example.com", 30, null, input, 0));
            input.add("SMS");
            assertEquals(List.of("NEWSLETTER"), consents);
        }
    }

    @Nested
    @DisplayName("premia powitalna w double")
    class WelcomeBonus {
        /**
         * Łapie: „porządek” typu kwot. 5% z 20,70 zł to w {@code double} 1,03499..., więc {@code Math.round}
         * daje 1,03 zł. {@code BigDecimal} z HALF_UP dałby 1,04 zł.
         */
        @Test
        @DisplayName("5% z 20,70 zł to 1,03 zł - wynik double przypięty co do grosza")
        void doubleRoundingIsPinned() {
            assertEquals(1.03, validator.welcomeBonus(new Registration("anna@example.com", 30, null, List.of(), 20.70)));
        }

        @Test
        @DisplayName("5% ze 100 zł to 5 zł, bez doładowania premii nie ma")
        void regularBonus() {
            assertEquals(5.00, validator.welcomeBonus(new Registration("anna@example.com", 30, null, List.of(), 100.00)));
            assertEquals(0.00, validator.welcomeBonus(new Registration("anna@example.com", 30, null, List.of(), 0.00)));
        }
    }
}
