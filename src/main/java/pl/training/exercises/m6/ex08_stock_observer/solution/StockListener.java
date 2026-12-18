package pl.training.exercises.m6.ex08_stock_observer.solution;

/** Obserwator zmian stanu. Interfejs należy do modułu magazynu. */
public interface StockListener {
    void onDecreased(StockDecreased event);
}
