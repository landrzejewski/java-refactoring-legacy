package pl.training.workshop.m6.s12_template_method.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m6.s12_template_method.Sale;

/** Krok 2: sortowanie i sumowanie pochodzą z {@link SalesReport}. Zaokrąglenie sumy na razie zostaje tutaj. */
public class HtmlSalesReport extends SalesReport {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public HtmlSalesReport() {
    }

    @Override
    public String render(List<Sale> sales) {
        List<Sale> sorted = sortedByDate(sales);
        StringBuilder out = new StringBuilder(header());
        for (Sale sale : sorted) {
            out.append(row(sale));
        }
        BigDecimal total = totalOf(sorted).setScale(2, RoundingMode.HALF_UP); // wymóg działu sprzedaży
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
