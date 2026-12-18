package pl.training.workshop.m5.s07_collapsehierarchy.step2;

import java.util.List;

/**
 * Krok 2 sceny s07: sala IMAX powstaje przez fabrykę {@code Hall.imax(...)}.
 *
 * Klasa {@code ImaxHall} nie ma już żadnych użyć. Opis i reguła VIP dla sali IMAX bez zmian.
 */
public final class HallCatalog {
    private final List<Hall> halls = List.of(
            new Hall("Sala 1", 12, 15, 10),
            new Hall("Sala 2", 10, 12, 9),
            // zmienione w kroku 2: było new ImaxHall(...)
            Hall.imax("Sala IMAX", 14, 22));

    public String describe(String name) {
        return halls.stream()
                .filter(hall -> hall.name().equals(name))
                .map(Hall::describe)
                .findFirst()
                .orElse("brak sali: " + name);
    }

    public boolean isVip(String name, int row) {
        return halls.stream().anyMatch(hall -> hall.name().equals(name) && hall.isVip(row));
    }
}
