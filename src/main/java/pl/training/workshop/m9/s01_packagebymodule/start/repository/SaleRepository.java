package pl.training.workshop.m9.s01_packagebymodule.start.repository;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s01_packagebymodule.start.model.Sale;

/**
 * Zapisane sprzedaże. Publiczne z tego samego powodu co pozostałe repozytoria: podział na warstwy wymusza
 * widoczność między pakietami.
 */
public final class SaleRepository {
    private final List<Sale> rows = new ArrayList<>();

    public void add(Sale sale) {
        rows.add(sale);
    }
}
