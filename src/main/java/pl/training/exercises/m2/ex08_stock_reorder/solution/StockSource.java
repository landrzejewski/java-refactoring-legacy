package pl.training.exercises.m2.ex08_stock_reorder.solution;

import java.util.List;

import pl.training.exercises.m2.ex08_stock_reorder.StockLevel;

/** Wyodrębniony interfejs bazy magazynu (Extract Interface). */
public interface StockSource {
    List<StockLevel> levels();
}
