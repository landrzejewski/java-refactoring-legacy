package pl.training.workshop.m7.s05_break_method.step5;

import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;

import pl.training.workshop.m7.s05_break_method.SaleEntry;

/** Faza 2: tekst raportu. Nie filtruje i nie sortuje - dostaje gotowe dane z fazy 1. */
final class SalesSummaryText {
    private SalesSummaryText() {
    }

    static String render(SalesSummary summary) {
        StringBuilder sb = new StringBuilder();
        sb.append("RAPORT SPRZEDAZY\n");
        for (SaleEntry e : summary.rows()) {
            String time = e.soldAt().format(DateTimeFormatter.ofPattern("HH:mm"));
            String amount = e.amount().setScale(2, RoundingMode.HALF_UP).toPlainString();
            sb.append(time).append(' ').append(e.sku()).append(" x").append(e.quantity())
                    .append(' ').append(amount).append('\n');
        }
        if (!summary.rows().isEmpty()) {
            sb.append("RAZEM: ").append(summary.rows().size()).append(" poz., ")
                    .append(summary.total().setScale(2, RoundingMode.HALF_UP).toPlainString()).append(" zl\n");
        }
        return sb.toString();
    }
}
