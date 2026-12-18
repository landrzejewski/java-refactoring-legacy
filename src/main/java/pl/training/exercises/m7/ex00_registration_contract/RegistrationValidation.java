package pl.training.exercises.m7.ex00_registration_contract;

import java.util.List;

/** Kontrakt ćwiczenia: przez ten interfejs testy rozmawiają ze start i z solution. Nie zmieniaj. */
public interface RegistrationValidation {

    /** Sprawdza formularz. Pierwsze naruszenie reguły kończy się {@code IllegalArgumentException}. */
    void validate(Registration registration);

    /** Zgody marketingowe z formularza, bez pustych pól. Moduł powitalny dopisuje do wyniku zgodę „TERMS”. */
    List<String> consentsOf(Registration registration);

    /** Premia powitalna: 5% doładowania portfela, zaokrąglona do grosza (w {@code double}). */
    double welcomeBonus(Registration registration);
}
