package pl.training.exercises.m3.ex02_library;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Punkt wejścia ćwiczenia - część kontraktu. Testy wywołują tylko te metody.
 * Tak z biblioteki korzysta reszta systemu, więc ta fasada musi zostać.
 */
public interface LibraryDesk {

    /** Kara za przetrzymanie przy zwrocie w dniu {@code returned}. */
    BigDecimal fine(Loan loan, LocalDate returned);

    /** Raport kar dla księgowości. */
    String accountingReport(List<ReturnedLoan> returns);

    /** Przypomnienia dla czytelników o otwartych wypożyczeniach, w kolejności wypożyczeń. */
    List<String> reminders(List<Loan> openLoans, LocalDate today);
}
