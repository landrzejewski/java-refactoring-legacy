package pl.training.workshop.m3.s00_design_cost.start;

import java.math.BigDecimal;
import java.util.List;

import pl.training.workshop.m3.s00_design_cost.Line;
import pl.training.workshop.m3.s00_design_cost.SalesDocuments;

/**
 * Projekt A (start): reguła VAT zapisana trzy razy - w koszyku, na fakturze i na paragonie, za każdym razem
 * inną konstrukcją języka. Wynik jest poprawny; drogo kosztuje dopiero następna zmiana stawki.
 */
public final class Shop implements SalesDocuments {
    private final Cart cart = new Cart();
    private final Invoice invoice = new Invoice();
    private final Receipt receipt = new Receipt();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Shop() {
    }

    @Override
    public BigDecimal cartTotal(List<Line> lines) {
        return cart.total(lines);
    }

    @Override
    public String invoice(List<Line> lines) {
        return invoice.summary(lines);
    }

    @Override
    public List<String> receipt(List<Line> lines) {
        return receipt.print(lines);
    }
}
