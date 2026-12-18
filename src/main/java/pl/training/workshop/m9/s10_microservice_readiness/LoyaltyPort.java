package pl.training.workshop.m9.s10_microservice_readiness;

import java.math.BigDecimal;

/**
 * Port programu lojalnościowego - wąski interfejs modułu, który przygotowujemy do wydzielenia (slajd 9.10).
 * Implementacja w procesie i zdalny klient spełniają ten sam port, więc moduł płatności nie wie, która z nich
 * działa (gałąź w kodzie, punkt 8.1). Nie zmieniaj go.
 */
public interface LoyaltyPort {
    /** Polecenie: nalicz punkty za opłacone zamówienie. Wynik może być „w toku”, gdy usługa nie odpowiedziała. */
    AwardResult award(String orderId, String customerId, BigDecimal total);

    /** Zapytanie bez skutków: ile punktów dałoby takie zamówienie. Służy weryfikacji w cieniu. */
    int quote(String customerId, BigDecimal total);
}
