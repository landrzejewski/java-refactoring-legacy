package pl.training.workshop.m7.s05_break_method.step4;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import pl.training.workshop.m7.s05_break_method.SaleEntry;
import pl.training.workshop.m7.s05_break_method.SalesReport;

/**
 * Krok 4: Inline Variable - zmienne {@code report} i {@code result} przestały cokolwiek wyjaśniać.
 * {@code valid} i {@code ordered} zostają, bo nazywają kroki (slajd 7.5). Zmienne {@code time} i {@code amount}
 * w {@code formatted} też zostają: wyjaśniają, co trafia do wiersza.
 */
public class SalesSummaryReport implements SalesReport {

    @Override
    public String build(List<SaleEntry> entries) {
        List<SaleEntry> valid = validated(entries);
        List<SaleEntry> ordered = ordered(valid);
        return formatted(ordered);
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

    /** Tekst raportu: nagłówek, wiersz na wpis, podsumowanie (tylko gdy są wpisy). */
    private String formatted(List<SaleEntry> list) {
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
        return sb.toString();
    }
}
