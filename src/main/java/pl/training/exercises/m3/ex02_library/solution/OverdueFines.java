package pl.training.exercises.m3.ex02_library.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import pl.training.exercises.m3.ex02_library.Loan;

/** Regulamin wypożyczeń: terminy i kary. Zmienia się, gdy dyrekcja zmienia regulamin. */
final class OverdueFines {

    private static final BigDecimal NO_FINE = new BigDecimal("0.00");

    LocalDate dueDate(Loan loan) {
        return MediaType.of(loan.mediaType()).dueDate(loan.borrowed());
    }

    BigDecimal fine(Loan loan, LocalDate returned) {
        long daysLate = ChronoUnit.DAYS.between(dueDate(loan), returned);
        if (daysLate <= 0) {
            return NO_FINE;
        }
        return MediaType.of(loan.mediaType()).fineFor(daysLate).setScale(2, RoundingMode.HALF_UP);
    }
}
