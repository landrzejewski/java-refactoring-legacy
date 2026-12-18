package pl.training.exercises.m3.ex02e_ship_order;

/** Symulowane API HTTP kuriera (szczegół techniczny). Testy podstawiają serwer kuriera. Nie zmieniaj. */
public interface CourierHttp {
    String post(String path, String json);
}
