package pl.training.exercises.m5.ex08_report_title.solution;

import java.time.LocalDate;

import pl.training.exercises.m5.ex08_report_title.SalesReport;

/**
 * Rozwiązanie: konstruktor tylko przypisuje pola. Tytuł jest liczony przy wywołaniu {@link #title()}, gdy
 * pola podklasy mają już wartości.
 */
public abstract class Report implements SalesReport {
    private final LocalDate from;
    private final LocalDate to;

    protected Report(LocalDate from, LocalDate to) {
        this.from = from;
        this.to = to;
    }

    /** Tytuł raportu. Nie wolno go wołać z konstruktora - korzysta z pól podklasy. */
    protected abstract String buildTitle();

    /** Szczegóły raportu pod tytułem. */
    protected abstract String details();

    protected LocalDate from() {
        return from;
    }

    protected LocalDate to() {
        return to;
    }

    @Override
    public final String title() {
        return buildTitle();
    }

    @Override
    public final String render() {
        return title() + "\n" + details();
    }
}
