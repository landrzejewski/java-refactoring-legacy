package pl.training.exercises.m5.ex02_company_tax_id;

import java.util.List;

/** Kontrakt ćwiczenia: obsługa klientów. Implementuje go {@code CustomerDesk} (konstruktor bez parametrów). */
public interface DeskOperations {
    CustomerView register(RegistrationForm form);

    /** Nagłówek faktury dla klienta o danym adresie e-mail. */
    String invoiceHeader(String email);

    /** Nazwy firm z NIP - adresaci oferty hurtowej. */
    List<String> businessNames();
}
