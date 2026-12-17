package pl.training.exercises.m6.ex03_pizzeria;

import java.math.BigDecimal;

/** Pozycja na paragonie - część kontraktu ćwiczenia. */
public record Receipt(String description, BigDecimal price) {
}
