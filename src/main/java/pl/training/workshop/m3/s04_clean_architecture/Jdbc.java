package pl.training.workshop.m3.s04_clean_architecture;

/** Symulowany sterownik bazy danych (krąg zewnętrzny: frameworki i sterowniki). Testy go podstawiają. Nie zmieniaj. */
public interface Jdbc {
    /** Wykonuje INSERT i zwraca wygenerowany identyfikator. */
    long insert(String sql, Object... params);
}
