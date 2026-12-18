package pl.training.workshop.m7.s05_break_method.step5;

import java.math.BigDecimal;
import java.util.List;

import pl.training.workshop.m7.s05_break_method.SaleEntry;

/** Struktura pośrednia między fazami: poprawne wpisy w kolejności raportu i ich suma. */
record SalesSummary(List<SaleEntry> rows, BigDecimal total) {
}
