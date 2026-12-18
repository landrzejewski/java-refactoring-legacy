package pl.training.workshop.m9.s01_packagebymodule.step2.sales;

import java.util.ArrayList;
import java.util.List;

/** Krok 2: bez zmian. */
public final class SaleRepository {
    private final List<Sale> rows = new ArrayList<>();

    public void add(Sale sale) {
        rows.add(sale);
    }
}
