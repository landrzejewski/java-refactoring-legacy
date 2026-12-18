package pl.training.workshop.m6.s12_template_method.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import pl.training.workshop.m6.s12_template_method.Sale;

/** Raport HTML dla panelu sprzedaży. Kopia algorytmu nr 2 - te same kroki, inne znaczniki i drobne różnice. */
public class HtmlSalesReport extends SalesReport {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public HtmlSalesReport() {
    }

    @Override
    public String render(List<Sale> sales) {
        List<Sale> copy = new ArrayList<>(sales);
        copy.sort(Comparator.comparing(Sale::date));
        StringBuilder html = new StringBuilder();
        html.append("<table>\n");
        html.append("<tr><th>date</th><th>order</th><th>amount</th></tr>\n");
        BigDecimal sum = BigDecimal.ZERO;
        for (Sale s : copy) {
            html.append("<tr><td>").append(s.date()).append("</td><td>").append(s.orderId())
                    .append("</td><td>").append(s.amount()).append("</td></tr>\n");
            sum = sum.add(s.amount());
        }
        sum = sum.setScale(2, RoundingMode.HALF_UP); // wymóg działu sprzedaży: suma na stronie zawsze z groszami
        html.append("<tr><td>total</td><td></td><td>").append(sum).append("</td></tr>\n");
        html.append("</table>");
        return html.toString();
    }
}
