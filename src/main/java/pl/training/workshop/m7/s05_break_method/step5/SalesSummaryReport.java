package pl.training.workshop.m7.s05_break_method.step5;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import pl.training.workshop.m7.s05_break_method.SaleEntry;
import pl.training.workshop.m7.s05_break_method.SalesReport;

/**
 * Krok 5: podział na fazy (Split Phase). Faza 1 zamienia surowe wpisy w {@link SalesSummary}
 * (odsiane, uporządkowane, z sumą). Faza 2 ({@link SalesSummaryText}) zna tylko tę strukturę i zajmuje się
 * wyłącznie tekstem. Każdą fazę można testować i zmieniać osobno: nowy format (CSV, HTML) to nowa faza 2.
 */
public class SalesSummaryReport implements SalesReport {

    @Override
    public String build(List<SaleEntry> entries) {
        List<SaleEntry> valid = validated(entries);
        List<SaleEntry> ordered = ordered(valid);
        return SalesSummaryText.render(summarized(ordered));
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

    /** Faza 1 kończy się strukturą pośrednią: wiersze w kolejności raportu i suma kwot. */
    private SalesSummary summarized(List<SaleEntry> ordered) {
        BigDecimal total = BigDecimal.ZERO;
        for (SaleEntry e : ordered) {
            total = total.add(e.amount());
        }
        return new SalesSummary(ordered, total);
    }
}
