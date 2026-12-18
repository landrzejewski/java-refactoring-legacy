package pl.training.workshop.m6.s12_template_method.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import pl.training.workshop.m6.s12_template_method.Sale;

/**
 * Krok 1: {@code header}, {@code row}, {@code footer} wyodrębnione pod tymi samymi nazwami co w CSV.
 * Zmienne lokalne nazwane jak w {@link CsvSalesReport} ({@code out}, {@code sale}, {@code total}), żeby w kroku 3
 * obie metody {@code render} dało się porównać linia po linii.
 */
public class HtmlSalesReport extends SalesReport {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public HtmlSalesReport() {
    }

    @Override
    public String render(List<Sale> sales) {
        List<Sale> sorted = new ArrayList<>(sales);
        sorted.sort(Comparator.comparing(Sale::date));
        StringBuilder out = new StringBuilder(header());
        BigDecimal total = BigDecimal.ZERO;
        for (Sale sale : sorted) {
            out.append(row(sale));
            total = total.add(sale.amount());
        }
        total = total.setScale(2, RoundingMode.HALF_UP); // wymóg działu sprzedaży: suma na stronie zawsze z groszami
        return out.append(footer(total)).toString();
    }

    protected String header() {
        return "<table>\n<tr><th>date</th><th>order</th><th>amount</th></tr>\n";
    }

    protected String row(Sale sale) {
        return "<tr><td>" + sale.date() + "</td><td>" + sale.orderId() + "</td><td>" + sale.amount() + "</td></tr>\n";
    }

    protected String footer(BigDecimal total) {
        return "<tr><td>total</td><td></td><td>" + total + "</td></tr>\n</table>";
    }
}
