package pl.training.workshop.m6.s12_template_method.step3;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import pl.training.workshop.m6.s12_template_method.Sale;
import pl.training.workshop.m6.s12_template_method.SalesReportRenderer;

/**
 * Krok 3: klasa bazowa deklaruje kroki różniące się jako abstrakcyjne (operacje pierwotne) i dwa punkty
 * zaczepienia (hooks) z domyślną implementacją. Obie metody {@code render} w podklasach mają teraz identyczną treść.
 */
public abstract class SalesReport implements SalesReportRenderer {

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
