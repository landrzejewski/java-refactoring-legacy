package pl.training.exercises.m3.ex04_returns_use_case;

/** Symulowany sterownik bazy danych. Testy go podstawiają. Nie zmieniaj. */
public interface Jdbc {
    long insert(String sql, Object... params);
}
