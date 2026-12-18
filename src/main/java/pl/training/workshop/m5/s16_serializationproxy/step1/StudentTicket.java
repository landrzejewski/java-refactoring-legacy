package pl.training.workshop.m5.s16_serializationproxy.step1;

import java.io.Serial;

/**
 * Krok 1 sceny s16: bilet dziedziczy {@code title} i {@code seat} z {@link Ticket}.
 *
 * Pułapka: {@code serialVersionUID} jest ten sam (1L), więc odczyt starych danych się udaje, ale tytuł
 * i miejsce są {@code null}: {@code "null null (legitymacja S-123)"}. Stały UID zapobiega wyjątkowi,
 * ale nie przenosi stanu między poziomami. To najgorsza kombinacja: cicha utrata danych.
 */
public final class StudentTicket extends Ticket {
    @Serial
    // pułapka: ten sam UID, więc stare dane czytają się bez błędu, ale bez title i seat
    private static final long serialVersionUID = 1L;

    private final String studentId;

    public StudentTicket(String title, String seat, String studentId) {
        super(title, seat);
        this.studentId = studentId;
    }

    public String describe() {
        return title() + " " + seat() + " (legitymacja " + studentId + ")";
    }
}
