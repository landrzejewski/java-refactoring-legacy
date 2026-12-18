package pl.training.workshop.m7.s05_break_method.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import pl.training.workshop.m7.s05_break_method.SaleEntry;
import pl.training.workshop.m7.s05_break_method.SalesReport;

/** Krok 1: wyodrębniony {@code validated} - fragment z jednym wejściem i jednym wynikiem. */
public class SalesSummaryReport implements SalesReport {

    @Override
    public String build(List<SaleEntry> entries) {
        List<SaleEntry> list = validated(entries);
        list.sort(new Comparator<SaleEntry>() {
            @Override
            public int compare(SaleEntry a, SaleEntry b) {
                int byTime = a.soldAt().compareTo(b.soldAt());
                if (byTime != 0) {
                    return byTime;
                }
                return a.sku().compareTo(b.sku());
            }
        });
        StringBuilder sb = new StringBuilder();
        sb.append("RAPORT SPRZEDAZY\n");
        BigDecimal total = BigDecimal.ZERO;
        for (SaleEntry e : list) {
            String time = e.soldAt().format(DateTimeFormatter.ofPattern("HH:mm"));
            String amount = e.amount().setScale(2, RoundingMode.HALF_UP).toPlainString();
            sb.append(time).append(' ').append(e.sku()).append(" x").append(e.quantity())
                    .append(' ').append(amount).append('\n');
            total = total.add(e.amount());
        }
        if (!list.isEmpty()) {
            sb.append("RAZEM: ").append(list.size()).append(" poz., ")
                    .append(total.setScale(2, RoundingMode.HALF_UP).toPlainString()).append(" zl\n");
        }
        String result = sb.toString();
        return result;
    }

    /** Wpisy, które da się pokazać w raporcie. Pętla przepisana dosłownie: null pomijany, wynik modyfikowalny. */
    private List<SaleEntry> validated(List<SaleEntry> entries) {
        List<SaleEntry> list = new ArrayList<>();
        for (SaleEntry e : entries) {
            if (e == null) {
                continue; // kasa offline wysyła puste wpisy
            }
            if (e.sku() == null || e.sku().isBlank() || e.quantity() <= 0) {
                continue;
            }
            list.add(e);
        }
        return list;
    }
}
