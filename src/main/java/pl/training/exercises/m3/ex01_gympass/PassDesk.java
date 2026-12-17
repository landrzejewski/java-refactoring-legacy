package pl.training.exercises.m3.ex01_gympass;

/** Punkt wejścia ćwiczenia - część kontraktu. Testy wywołują tylko te metody. */
public interface PassDesk {

    /** Sprzedaż nowego karnetu na {@code months} miesięcy. */
    Quote sell(PassType type, int months, boolean student);

    /** Przedłużenie karnetu, który wygasł {@code daysAfterExpiry} dni temu (0 - przedłużenie w terminie). */
    Quote renew(PassType type, int months, boolean student, int daysAfterExpiry);
}
