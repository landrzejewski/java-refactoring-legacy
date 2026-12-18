package pl.training.workshop.m3.s02d_isp.step3;

import java.math.BigDecimal;
import java.time.YearMonth;

/** Krok 3: raport miesięczny zależy tylko od roli {@link RevenueReport}. */
public final class MonthlyReport {
    private final RevenueReport invoices;

    public MonthlyReport(RevenueReport invoices) {
        this.invoices = invoices;
    }

    public BigDecimal revenue(YearMonth month) {
        return invoices.monthlyRevenue(month);
    }
}
