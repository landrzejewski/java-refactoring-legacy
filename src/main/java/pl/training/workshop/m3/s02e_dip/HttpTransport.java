package pl.training.workshop.m3.s02e_dip;

/**
 * Symulowana biblioteka HTTP (szczegół techniczny spoza aplikacji). Testy podstawiają za nią serwer
 * operatora płatności. Nie zmieniaj.
 */
public interface HttpTransport {
    /** Wysyła formularz i zwraca treść odpowiedzi. */
    String post(String url, String body);
}
