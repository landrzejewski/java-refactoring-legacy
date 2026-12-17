package pl.training.exercises.m5.ex03_warehouse.solution;

import java.util.List;

public interface StockHistory {

    int balanceOf(String sku);

    List<StockMovement> movementsOf(String sku);

    List<String> skus();
}
