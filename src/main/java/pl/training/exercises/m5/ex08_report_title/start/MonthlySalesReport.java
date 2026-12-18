package pl.training.exercises.m5.ex08_report_title.start;

import java.math.BigDecimal;
import java.time.YearMonth;

/** Raport miesięczny dla regionu. Tytuł działa, bo korzysta tylko z pól klasy bazowej. */
public class MonthlySalesReport extends Report {
    private final String region;
    private final BigDecimal revenue;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public MonthlySalesReport(YearMonth month, String region, BigDecimal revenue) {
        super(month.atDay(1), month.atEndOfMonth());
        this.region = region;
        this.revenue = revenue;
    }

    @Override
    protected String buildTitle() {
        return "Sprzedaż miesięczna " + YearMonth.from(from());
    }

    @Override
    protected String details() {
        return "Region: " + region + "\nPrzychód: " + revenue + " zł";
    }
}
