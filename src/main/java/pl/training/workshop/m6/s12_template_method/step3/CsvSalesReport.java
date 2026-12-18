package pl.training.workshop.m6.s12_template_method.step3;

import java.math.BigDecimal;
import java.util.List;

import pl.training.workshop.m6.s12_template_method.Sale;

/** Krok 3: pomijanie zer przeniesione do haka {@link #includes(Sale)}. Treść {@code render} taka sama jak w HTML. */
public class CsvSalesReport extends SalesReport {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CsvSalesReport() {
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
        return "date;order;amount\n";
    }

    @Override
    protected String row(Sale sale) {
        return sale.date() + ";" + sale.orderId() + ";" + sale.amount() + "\n";
    }

    @Override
    protected String footer(BigDecimal total) {
        return "total;" + total;
    }

    /** Do decyzji właściciela reguły: czy zera mają znikać z CSV (i czy też z HTML). Do tego czasu bez zmian. */
    @Override
    protected boolean includes(Sale sale) {
        return sale.amount().signum() != 0;
    }
}
