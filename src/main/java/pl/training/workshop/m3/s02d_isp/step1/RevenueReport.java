package pl.training.workshop.m3.s02d_isp.step1;

import java.math.BigDecimal;
import java.time.YearMonth;

/** Rola wobec raportu miesięcznego: tylko przychód. */
public interface RevenueReport {
    BigDecimal monthlyRevenue(YearMonth month);
}
