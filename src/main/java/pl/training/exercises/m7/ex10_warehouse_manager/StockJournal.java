package pl.training.exercises.m7.ex10_warehouse_manager;

/** Dziennik ruchów magazynowych (dokument dla księgowości). Kontrakt, nie zmieniaj. */
public interface StockJournal {
    void record(String entry);
}
