package pl.training.workshop.m6.s12_template_method.step4;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m6.s12_template_method.Sale;

/** Krok 4: podklasa dostarcza tylko format (operacje pierwotne) i hak zaokrąglenia sumy. Algorytm jest w {@link SalesReport}. */
public class HtmlSalesReport extends SalesReport {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public HtmlSalesReport() {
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
