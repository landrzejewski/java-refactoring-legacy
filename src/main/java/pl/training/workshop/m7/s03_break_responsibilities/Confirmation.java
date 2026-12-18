package pl.training.workshop.m7.s03_break_responsibilities;

import java.math.BigDecimal;

/** Potwierdzenie zamówienia zwracane do sklepu: kwota do zapłaty. Nie zmieniaj. */
public record Confirmation(BigDecimal total) {
}
