package pl.training.exercises.m4.ex03_restaurant;

import java.time.LocalDateTime;

/** Rezerwacja stolika - część kontraktu ćwiczenia. Nie zmieniaj tego typu: korzystają z niego testy. */
public record Reservation(String id, int tableNumber, String guest, int people, LocalDateTime start) {
}
