package pl.training.workshop.m6.s12_template_method.step4;

import java.math.BigDecimal;

import pl.training.workshop.m6.s12_template_method.Sale;

/** Krok 4: podklasa dostarcza tylko format (operacje pierwotne) i hak pomijania zer. Algorytm jest w {@link SalesReport}. */
public class CsvSalesReport extends SalesReport {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CsvSalesReport() {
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
