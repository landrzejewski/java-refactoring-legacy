package pl.training.exercises.m5.ex08_report_title.solution;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Raport dzienny. */
public class DailySalesReport extends Report {
    private final BigDecimal revenue;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public DailySalesReport(LocalDate day, BigDecimal revenue) {
        super(day, day);
        this.revenue = revenue;
    }

    @Override
    protected String buildTitle() {
        return "Sprzedaż dzienna " + from();
    }

    @Override
    protected String details() {
        return "Przychód: " + revenue + " zł";
    }
}
