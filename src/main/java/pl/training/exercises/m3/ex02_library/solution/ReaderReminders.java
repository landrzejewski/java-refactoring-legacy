package pl.training.exercises.m3.ex02_library.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m3.ex02_library.Loan;

/** Przypomnienia dla czytelników. Zmienia się, gdy prosi o to dział obsługi czytelników. */
final class ReaderReminders {

    private final OverdueFines fines;

    ReaderReminders(OverdueFines fines) {
        this.fines = fines;
    }

    List<String> remindersFor(List<Loan> openLoans, LocalDate today) {
        List<String> reminders = new ArrayList<>();
        for (Loan loan : openLoans) {
            LocalDate due = fines.dueDate(loan);
            if (today.isAfter(due)) {
                reminders.add(loan.reader() + ": termin zwrotu " + describe(loan) + " minal " + due
                        + ", kara na dzis " + amount(fines.fine(loan, today)));
            } else if (today.plusDays(1).equals(due)) {
                reminders.add(loan.reader() + ": jutro mija termin zwrotu " + describe(loan));
            }
        }
        return reminders;
    }

    private static String describe(Loan loan) {
        return "'" + loan.title() + "' (" + MediaType.of(loan.mediaType()).label() + ")";
    }

    private static String amount(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
