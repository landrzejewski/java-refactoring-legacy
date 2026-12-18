package pl.training.exercises.m5.ex03_customer_request;

import java.time.LocalDate;

/**
 * Kontrakt ćwiczenia: zgłoszenie klienta widziane przez testy. Implementują go {@code ReturnRequest}
 * i {@code ComplaintRequest}. Nie zmieniaj go.
 */
public interface ServiceRequest {
    /** Sygnatura zgłoszenia, np. {@code ZW/123}, {@code RK/77}, {@code RK-G/78} (reklamacja z gwarancji). */
    String reference();

    /** Zgłoszenie jest zaległe, jeśli od złożenia minęło więcej niż 14 dni. */
    boolean isOverdue(LocalDate today);
}
