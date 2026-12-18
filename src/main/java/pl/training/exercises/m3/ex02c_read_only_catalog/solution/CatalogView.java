package pl.training.exercises.m3.ex02c_read_only_catalog.solution;

import java.math.BigDecimal;

/** Zdolność „ma ceny”. Implementują ją wszystkie katalogi. */
public interface CatalogView {
    String name();

    BigDecimal price(String sku);

    Iterable<String> skus();
}
