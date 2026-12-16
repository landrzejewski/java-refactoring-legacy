package pl.training.workshop.m9.s01_packagebymodule.step3.sales;

import java.util.ArrayList;
import java.util.List;

final class SaleRepository {
    private final List<Sale> rows = new ArrayList<>();

    void add(Sale sale) {
        rows.add(sale);
    }
}
