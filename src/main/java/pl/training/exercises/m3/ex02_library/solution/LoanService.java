package pl.training.exercises.m3.ex02_library.solution;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import pl.training.exercises.m3.ex02_library.LibraryDesk;
import pl.training.exercises.m3.ex02_library.Loan;
import pl.training.exercises.m3.ex02_library.ReturnedLoan;

/** Fasada dla reszty systemu. Nie ma własnej logiki: przekazuje wywołania do klas, z których każda ma jednego aktora. */
public class LoanService implements LibraryDesk {

    private final OverdueFines fines = new OverdueFines();
    private final AccountingReport accounting = new AccountingReport(fines);
    private final ReaderReminders reminders = new ReaderReminders(fines);

    @Override
    public BigDecimal fine(Loan loan, LocalDate returned) {
        return fines.fine(loan, returned);
    }

    @Override
    public String accountingReport(List<ReturnedLoan> returns) {
        return accounting.render(returns);
    }

    @Override
    public List<String> reminders(List<Loan> openLoans, LocalDate today) {
        return reminders.remindersFor(openLoans, today);
    }
}
