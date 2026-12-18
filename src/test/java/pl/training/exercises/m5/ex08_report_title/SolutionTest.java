package pl.training.exercises.m5.ex08_report_title;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m5.ex08_report_title.solution.DailySalesReport;
import pl.training.exercises.m5.ex08_report_title.solution.MonthlySalesReport;

@DisplayName("m5/ex08 solution")
final class SolutionTest extends ReportTitleContractTest {
    @Override
    protected SalesReport newDailyReport(LocalDate day, BigDecimal revenue) {
        return new DailySalesReport(day, revenue);
    }

    @Override
    protected SalesReport newMonthlyReport(YearMonth month, String region, BigDecimal revenue) {
        return new MonthlySalesReport(month, region, revenue);
    }

    @Override
    protected boolean monthlyTitleShowsRegion() {
        return true;
    }
}
