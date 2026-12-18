package pl.training.exercises.m5.ex03_customer_request;

import java.time.LocalDate;

/**
 * Kontrakt ćwiczenia: formularz ze strony sklepu. {@code complaint == false} to zwrot towaru,
 * {@code warranty} ma znaczenie tylko dla reklamacji.
 */
public record RequestForm(boolean complaint, boolean warranty, String id, LocalDate submittedOn) {
}
