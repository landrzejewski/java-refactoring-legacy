package pl.training.workshop.m6.s12_template_method.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m6.s12_template_method.Sale;

/** Krok 3: zaokrąglenie sumy przeniesione do haka {@link #roundTotal(BigDecimal)}. Treść {@code render} taka sama jak w CSV. */
public class HtmlSalesReport extends SalesReport {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public HtmlSalesReport() {
    }

    @Override
    public String render(List<Sale> sales) {
        List<Sale> rows = sortedByDate(sales).stream().filter(this::includes).toList();
        StringBuilder out = new StringBuilder(header());
        for (Sale sale : rows) {
            out.append(row(sale));
        }
        return out.append(footer(roundTotal(totalOf(rows)))).toString(); // suma z tych samych wierszy co raport
    }

    @Override
    protected String header() {
        return "<table>\n<tr><th>date</th><th>order</th><th>amount</th></tr>\n";
    }

    @Override
    protected String row(Sale sale) {
        return "<tr><td>" + sale.date() + "</td><td>" + sale.orderId() + "</td><td>" + sale.amount() + "</td></tr>\n";
    }

    @Override
    protected String footer(BigDecimal total) {
        return "<tr><td>total</td><td></td><td>" + total + "</td></tr>\n</table>";
    }

    /** Różnica celowa (wymóg działu sprzedaży): suma na stronie zawsze z groszami, HALF_UP. */
    @Override
    protected BigDecimal roundTotal(BigDecimal total) {
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
