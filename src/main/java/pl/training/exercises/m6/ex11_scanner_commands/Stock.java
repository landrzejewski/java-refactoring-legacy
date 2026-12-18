package pl.training.exercises.m6.ex11_scanner_commands;

/** Odbiorca: stany magazynowe w lokalizacjach (regał-półka, np. {@code A1}). */
public interface Stock {
    int quantity(String sku, String location);

    void add(String sku, String location, int quantity);

    void remove(String sku, String location, int quantity);

    /** Korekta inwentaryzacyjna o {@code delta} sztuk z podanym powodem (trafia do raportu strat). */
    void adjust(String sku, String location, int delta, String reason);
}
