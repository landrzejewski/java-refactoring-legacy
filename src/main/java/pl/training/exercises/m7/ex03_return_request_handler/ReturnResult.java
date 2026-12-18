package pl.training.exercises.m7.ex03_return_request_handler;

import java.math.BigDecimal;

/** Wynik obsługi zwrotu: kwota oddana klientowi. Nie zmieniaj. */
public record ReturnResult(BigDecimal refunded) {
}
