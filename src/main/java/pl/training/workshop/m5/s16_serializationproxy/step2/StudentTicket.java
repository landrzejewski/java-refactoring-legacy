package pl.training.workshop.m5.s16_serializationproxy.step2;

import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.Serial;
import java.io.Serializable;

/**
 * Krok 2 sceny s16: Serialization Proxy (Bloch, "Effective Java", Item 90).
 *
 * Co się zmieniło: {@code writeReplace()} podstawia do strumienia płaski rekord {@code SerializedForm}
 * z trzema napisami, a jego {@code readResolve()} odtwarza bilet przez publiczny konstruktor.
 * {@code readObject(...)} odrzuca każdy strumień, który próbowałby zbudować bilet z pominięciem
 * {@code SerializedForm}. Hierarchia klasy przestaje być formatem danych.
 *
 * {@code serialVersionUID = 2L} to świadoma deklaracja nowego formatu. Zmiana zachowania (zamierzona):
 * stare dane są odrzucane głośno ({@code InvalidClassException}) zamiast czytane z utratą pól.
 * Ich migracja (czytnik v1 albo konwersja offline) to osobne zadanie.
 */
public final class StudentTicket extends Ticket implements Serializable {
    @Serial
    private static final long serialVersionUID = 2L;

    private final String studentId;

    public StudentTicket(String title, String seat, String studentId) {
        super(title, seat);
        this.studentId = studentId;
    }

    public String describe() {
        return title() + " " + seat() + " (legitymacja " + studentId + ")";
    }

    @Serial
    // dodane w kroku 2: do strumienia trafia SerializedForm, nie StudentTicket
    private Object writeReplace() {
        return new SerializedForm(title(), seat(), studentId);
    }

    @Serial
    // strażnik: nikt nie odczyta biletu z pominięciem SerializedForm
    private void readObject(ObjectInputStream in) throws InvalidObjectException {
        throw new InvalidObjectException("StudentTicket czytamy tylko przez SerializedForm");
    }

    private record SerializedForm(String title, String seat, String studentId) implements Serializable {
        @Serial
        private Object readResolve() {
            return new StudentTicket(title, seat, studentId);
        }
    }
}
