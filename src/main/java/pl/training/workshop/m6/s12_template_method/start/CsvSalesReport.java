package pl.training.workshop.m6.s12_template_method.start;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import pl.training.workshop.m6.s12_template_method.Sale;

/** Raport CSV dla księgowości. Kopia algorytmu nr 1. */
public class CsvSalesReport extends SalesReport {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CsvSalesReport() {
    }

    @Override
    public String render(List<Sale> sales) {
        List<Sale> sorted = sales.stream().sorted(Comparator.comparing(Sale::date)).toList();
        StringBuilder out = new StringBuilder("date;order;amount\n");
        BigDecimal total = BigDecimal.ZERO;
        for (Sale sale : sorted) {
            if (sale.amount().signum() == 0) {
                continue; // wiersze zerowe pomijane - nikt nie pamięta, kto i dlaczego o to prosił
            }
            out.append(sale.date()).append(';').append(sale.orderId()).append(';').append(sale.amount()).append('\n');
            total = total.add(sale.amount());
        }
        return out.append("total;").append(total).toString();
    }
}
