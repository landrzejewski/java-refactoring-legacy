package pl.training.exercises.m3.ex04_returns_use_case;

/** Symulowane API HTTP kuriera: zwraca numer zlecenia odbioru. Testy je podstawiają. Nie zmieniaj. */
public interface CourierHttp {
    String post(String path, String form);
}
