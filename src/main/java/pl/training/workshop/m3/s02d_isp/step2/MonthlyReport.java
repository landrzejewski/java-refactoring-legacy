package pl.training.workshop.m3.s02d_isp.step2;

import java.math.BigDecimal;
import java.time.YearMonth;

/** Raport miesięczny: potrzebuje tylko przychodu, a zależy od całego {@link InvoiceService}. */
public final class MonthlyReport {
    private final InvoiceService invoices;

    public MonthlyReport(InvoiceService invoices) {
        this.invoices = invoices;
    }

    public BigDecimal revenue(YearMonth month) {
        return invoices.monthlyRevenue(month);
    }
}
