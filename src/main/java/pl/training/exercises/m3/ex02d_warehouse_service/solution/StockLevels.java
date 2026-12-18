package pl.training.exercises.m3.ex02d_warehouse_service.solution;

import java.util.List;

/** Rola wobec zakupów: produkty ze stanem poniżej progu, posortowane: {@code "SKU (n szt.)"}. */
public interface StockLevels {
    List<String> lowStock(int threshold);
}
