package pl.training.workshop.m8.s01c_parallel_run;

import java.math.BigDecimal;

/** Zapis oferty w bazie. */
public interface QuoteStore {
    void save(String quoteId, BigDecimal total);
}
