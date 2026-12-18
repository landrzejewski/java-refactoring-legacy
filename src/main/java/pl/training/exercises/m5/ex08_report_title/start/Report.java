package pl.training.exercises.m5.ex08_report_title.start;

import java.time.LocalDate;

import pl.training.exercises.m5.ex08_report_title.SalesReport;

/** Raport za okres. Tytuł jest liczony raz, w konstruktorze. */
public abstract class Report implements SalesReport {
    private final LocalDate from;
    private final LocalDate to;
    private final String title;

    protected Report(LocalDate from, LocalDate to) {
        this.from = from;
        this.to = to;
        this.title = buildTitle(); // metoda nadpisywana w konstruktorze
    }

    /** Tytuł raportu. Wołany z konstruktora {@code Report}. */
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
    public String title() {
        return title;
    }

    @Override
    public String render() {
        return title + "\n" + details();
    }
}
