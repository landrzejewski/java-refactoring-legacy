package pl.training.workshop.m7.s03_breakresponsibilities;

import java.util.ArrayList;
import java.util.List;

/**
 * Stabilny kontrakt sceny: skrzynka nadawcza.
 *
 * To efekt uboczny, który test obserwuje obok wyniku book(). Dzięki temu test wykryje,
 * gdyby po podziale klas powiadomienie poszło przy błędzie walidacji, poszło dwa razy
 * albo miało inną treść.
 */
public final class Outbox {
    private final List<String> sent = new ArrayList<>();

    public void send(String to, String text) {
        sent.add(to + ": " + text);
    }

    public List<String> sent() {
        return List.copyOf(sent);
    }
}
