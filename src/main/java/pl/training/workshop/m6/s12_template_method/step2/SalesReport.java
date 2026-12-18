package pl.training.workshop.m6.s12_template_method.step2;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import pl.training.workshop.m6.s12_template_method.Sale;
import pl.training.workshop.m6.s12_template_method.SalesReportRenderer;

/**
 * Krok 2: kroki wspólne dla obu formatów przeniesione w górę (Pull Up Method).
 *
 * <p>Sortowanie było zapisane na dwa sposoby (strumień w CSV, kopia i {@code sort} w HTML). Oba są stabilne
 * i nie zmieniają listy wywołującego, więc to różnica przypadkowa - znika. Zostaje wersja na strumieniu.
 */
public abstract class SalesReport implements SalesReportRenderer {

    /** Rosnąco po dacie; sortowanie stabilne, więc sprzedaż z tego samego dnia zostaje w kolejności wejścia. */
    protected List<Sale> sortedByDate(List<Sale> sales) {
        return sales.stream().sorted(Comparator.comparing(Sale::date)).toList();
    }

    protected BigDecimal totalOf(List<Sale> sales) {
        return sales.stream().map(Sale::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
