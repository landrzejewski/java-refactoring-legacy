package pl.training.workshop.m6.s12_template_method.step2;

import java.math.BigDecimal;
import java.util.List;

import pl.training.workshop.m6.s12_template_method.Sale;

/**
 * Krok 2: sortowanie i sumowanie pochodzą z {@link SalesReport}.
 *
 * <p>Suma liczona jest z tych samych wierszy, które trafiają do raportu. Kusi, żeby wspólne {@code totalOf}
 * dostało wszystkie wiersze, także pominięte zera: wartość sumy by się nie zmieniła, ale {@code BigDecimal.add}
 * bierze większą skalę, więc 12.5 + 0.00 daje 12.50 zamiast 12.5 (test {@code skippedZeroRowDoesNotChangeTotalScale}).
 */
public class CsvSalesReport extends SalesReport {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CsvSalesReport() {
    }

    @Override
    public String render(List<Sale> sales) {
        List<Sale> rows = sortedByDate(sales).stream()
                .filter(sale -> sale.amount().signum() != 0) // wiersze zerowe pomijane - nikt nie pamięta, kto i dlaczego o to prosił
                .toList();
        StringBuilder out = new StringBuilder(header());
        for (Sale sale : rows) {
            out.append(row(sale));
        }
        return out.append(footer(totalOf(rows))).toString();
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
