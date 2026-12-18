package pl.training.workshop.m6.s12_template_method.step1;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import pl.training.workshop.m6.s12_template_method.Sale;

/**
 * Krok 1: fragmenty, którymi formaty się różnią, wyodrębnione do metod {@code header}, {@code row}, {@code footer}.
 * Te same nazwy i sygnatury co w {@link HtmlSalesReport} - to warunek kroku 4.
 */
public class CsvSalesReport extends SalesReport {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CsvSalesReport() {
    }

    @Override
    public String render(List<Sale> sales) {
        List<Sale> sorted = sales.stream().sorted(Comparator.comparing(Sale::date)).toList();
        StringBuilder out = new StringBuilder(header());
        BigDecimal total = BigDecimal.ZERO;
        for (Sale sale : sorted) {
            if (sale.amount().signum() == 0) {
                continue; // wiersze zerowe pomijane - nikt nie pamięta, kto i dlaczego o to prosił
            }
            out.append(row(sale));
            total = total.add(sale.amount());
        }
        return out.append(footer(total)).toString();
    }

    protected String header() {
        return "date;order;amount\n";
    }

    protected String row(Sale sale) {
        return sale.date() + ";" + sale.orderId() + ";" + sale.amount() + "\n";
    }

    protected String footer(BigDecimal total) {
        return "total;" + total;
    }
}
