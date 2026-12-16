package pl.training.workshop.m9.s06_modularmonolith.step2.loyalty;

import java.util.HashMap;
import java.util.Map;

/** Właściciel punktów i reguły "punkt za każde pełne 10 zł za bilety". */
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
