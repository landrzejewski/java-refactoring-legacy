package pl.training.workshop.m3.s00_design_cost.step1;

import java.math.BigDecimal;
import java.util.List;

import pl.training.workshop.m3.s00_design_cost.Line;
import pl.training.workshop.m3.s00_design_cost.SalesDocuments;

/**
 * Projekt B (step1): reguła VAT ma jednego właściciela, {@link TaxPolicy}. Dokumenty tylko z niej korzystają.
 */
public final class Shop implements SalesDocuments {
    private final TaxPolicy tax = new TaxPolicy();
    private final Cart cart = new Cart(tax);
    private final Invoice invoice = new Invoice(tax);
    private final Receipt receipt = new Receipt(tax);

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
