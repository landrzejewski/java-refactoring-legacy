package pl.training.workshop.m9.s01_packagebymodule.step1.sales;

import java.util.ArrayList;
import java.util.List;

/** Krok 1: przeniesione do modułu {@code sales}. Jako jedyne repozytorium jest już w module swojego właściciela. */
public final class SaleRepository {
    private final List<Sale> rows = new ArrayList<>();

    public void add(Sale sale) {
        rows.add(sale);
    }
}
