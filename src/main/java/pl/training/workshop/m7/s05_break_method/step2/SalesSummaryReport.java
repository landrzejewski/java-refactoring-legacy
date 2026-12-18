package pl.training.workshop.m7.s05_break_method.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import pl.training.workshop.m7.s05_break_method.SaleEntry;
import pl.training.workshop.m7.s05_break_method.SalesReport;

/** Krok 2: wyodrębniony {@code ordered}. Nazwa mówi o celu, a nie o algorytmie („sortByTimeThenSku”). */
public class SalesSummaryReport implements SalesReport {

    @Override
    public String build(List<SaleEntry> entries) {
        List<SaleEntry> valid = validated(entries);
        List<SaleEntry> list = ordered(valid);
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

    /** Kolejność raportu: czas sprzedaży, przy remisie SKU. Sortuje KOPIĘ - lista wejściowa zostaje nietknięta. */
    private List<SaleEntry> ordered(List<SaleEntry> valid) {
        List<SaleEntry> list = new ArrayList<>(valid);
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
        return list;
    }
}
