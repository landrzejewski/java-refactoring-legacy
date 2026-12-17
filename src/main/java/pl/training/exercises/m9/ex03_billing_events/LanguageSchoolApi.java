package pl.training.exercises.m9.ex03_billing_events;

import java.util.List;

/**
 * Punkt wejścia ćwiczenia - część kontraktu. Testy wywołują tylko te metody.
 * Błędy biznesowe wracają jako tekst zaczynający się od "ERROR: ".
 */
public interface LanguageSchoolApi {

    /** Wystawia fakturę za kurs (kwota w pełnych złotych) i zwraca jej numer ("FV-1", "FV-2"...). */
    String issueInvoice(String email, int amount);

    /** Obciąża kartę i oznacza fakturę jako opłaconą: "OPLACONO FV-1 kwota 120" albo błąd. */
    String pay(String invoiceId);

    /** Uruchamia dostarczanie zaległych zdarzeń do innych modułów. Gdy nie ma czego dostarczać, nic nie robi. */
    void deliverEvents();

    /** "WYSTAWIONA", "OPLACONA" albo błąd. */
    String status(String invoiceId);

    int points(String email);

    List<String> mails();

    List<String> cardCharges();
}
