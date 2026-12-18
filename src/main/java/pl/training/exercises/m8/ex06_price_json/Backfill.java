package pl.training.exercises.m8.ex06_price_json;

/** Uzupełnianie starych wierszy. W rozwiązaniu: {@code new PriceBackfill(ProductTable)}. */
public interface Backfill {
    int runBatch(int size);

    int remaining();
}
