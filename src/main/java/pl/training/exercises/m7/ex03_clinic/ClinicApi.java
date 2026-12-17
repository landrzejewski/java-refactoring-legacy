package pl.training.exercises.m7.ex03_clinic;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

/** Punkt wejścia ćwiczenia - część kontraktu. Testy wywołują tylko te metody. */
public interface ClinicApi {

    void addDoctor(Doctor doctor);

    void addPatient(Patient patient);

    /**
     * Rezerwuje wizytę i wysyła pacjentowi SMS z potwierdzeniem.
     *
     * @return identyfikator wizyty: "V-1", "V-2", ...
     * @throws IllegalArgumentException gdy pacjent albo lekarz jest nieznany
     * @throws IllegalStateException    gdy termin jest niedozwolony albo zajęty
     */
    String book(String patientId, String doctorId, LocalDateTime start);

    /** Wysyła SMS-y z przypomnieniem o jutrzejszych wizytach (jutro = dzień po {@code today}). Zwraca liczbę wysłanych. */
    int sendReminders(LocalDate today);

    /** Rachunek za wizytę: ile płaci pacjent, a ile NFZ. */
    String bill(String visitId);

    /** Miesięczne rozliczenie wizyt pacjentów ubezpieczonych w NFZ. */
    String nfzReport(YearMonth month);
}
