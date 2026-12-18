package pl.training.workshop.m3.s04_clean_architecture;

import java.util.Map;

/**
 * Kontrakt sceny: punkt HTTP {@code POST /orders} widziany przez testy. Ciało żądania jako mapa
 * (bez Springa), odpowiedź {@code "201 <id>"}. Nie zmieniaj.
 */
public interface OrderEndpoint {
    String create(Map<String, String> body);
}
