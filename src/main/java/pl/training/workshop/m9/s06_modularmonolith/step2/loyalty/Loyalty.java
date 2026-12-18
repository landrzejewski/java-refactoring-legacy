package pl.training.workshop.m9.s06_modularmonolith.step2.loyalty;

import java.util.HashMap;
import java.util.Map;

/**
 * Krok 2: właściciel punktów i reguły „punkt za każde pełne 10 zł za bilety”. Sprzedaż prosi o
 * {@code award} i {@code takeBack}, zamiast pisać do mapy. Liczy na {@code double} tak jak stary kod, żeby golden
 * master się nie zmienił.
 */
public final class Loyalty {
    private final Map<String, Integer> points = new HashMap<>();

    public int points(String email) {
        return points.getOrDefault(email, 0);
    }

    public int pointsFor(double ticketsSum) {
        return (int) (ticketsSum / 10);
    }

    public void award(String email, double ticketsSum) {
        points.put(email, points(email) + pointsFor(ticketsSum));
    }

    public void takeBack(String email, double ticketsSum) {
        points.put(email, Math.max(0, points(email) - pointsFor(ticketsSum)));
    }
}
