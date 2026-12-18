package pl.training.workshop.m6.s12_template_method.step4;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import pl.training.workshop.m6.s12_template_method.Sale;
import pl.training.workshop.m6.s12_template_method.SalesReportRenderer;

/**
 * Krok 4: Metoda szablonowa (Template Method) kompletna. {@link #render(List)} jest {@code final}: kolejność kroków
 * ustala klasa bazowa i woła metody podklas (zasada Hollywood: „nie dzwoń do nas, my zadzwonimy do ciebie”).
 *
 * <p>Nie wołaj metod przeznaczonych do nadpisania z konstruktora tej klasy - wykonałyby się, zanim podklasa
 * zainicjuje swoje pola (slajd „Metoda szablonowa a Strategia”).
 */
public abstract class SalesReport implements SalesReportRenderer {

    @Override
    public final String render(List<Sale> sales) {
        List<Sale> rows = sortedByDate(sales).stream().filter(this::includes).toList();
        StringBuilder out = new StringBuilder(header());
        for (Sale sale : rows) {
            out.append(row(sale));
        }
        return out.append(footer(roundTotal(totalOf(rows)))).toString(); // suma z tych samych wierszy co raport
    }

    protected abstract String header();

    protected abstract String row(Sale sale);

    protected abstract String footer(BigDecimal total);

    /**
     * Hak: czy sprzedaż trafia do raportu - do wierszy i do sumy. Domyślnie każda.
     * Nadpisuje go tylko CSV (pomija zera) - status tej różnicy jest NIEJASNY, do decyzji właściciela reguły.
     */
    protected boolean includes(Sale sale) {
        return true;
    }

    /** Hak: zaokrąglenie sumy przed stopką. Domyślnie bez zmian; HTML zaokrągla celowo (wymóg działu sprzedaży). */
    protected BigDecimal roundTotal(BigDecimal total) {
        return total;
    }

    /** Rosnąco po dacie; sortowanie stabilne, więc sprzedaż z tego samego dnia zostaje w kolejności wejścia. */
    protected List<Sale> sortedByDate(List<Sale> sales) {
        return sales.stream().sorted(Comparator.comparing(Sale::date)).toList();
    }

    protected BigDecimal totalOf(List<Sale> sales) {
        return sales.stream().map(Sale::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
