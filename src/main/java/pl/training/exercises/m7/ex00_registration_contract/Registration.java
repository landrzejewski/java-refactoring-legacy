package pl.training.exercises.m7.ex00_registration_contract;

import java.util.List;

/**
 * Formularz rejestracji klienta sklepu. Telefon jest opcjonalny ({@code null}), zgody marketingowe przychodzą
 * z formularza jako lista, w której puste pola są {@code null}. Doładowanie portfela jest w {@code double},
 * jak w całym starym systemie. Nie zmieniaj.
 */
public record Registration(String email, int age, String phone, List<String> consents, double walletTopUp) {
}
