package pl.training.exercises.m5.ex02_company_tax_id;

/**
 * Formularz rejestracji ze sklepu. Pole NIP jest widoczne dla wszystkich, więc osoby prywatne czasem je wypełniają.
 */
public record RegistrationForm(boolean company, String name, String email, String taxId) {
}
