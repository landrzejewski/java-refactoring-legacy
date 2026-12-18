package pl.training.exercises.m8.ex01b_returns_api;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Wiersz tabeli zwrotów, wspólnej dla starej i nowej obsługi. Status: REGISTERED albo REFUNDED. */
public record ReturnRow(String id, String orderId, BigDecimal amount, LocalDate registeredOn, String status) {

    public ReturnRow withStatus(String newStatus) {
        return new ReturnRow(id, orderId, amount, registeredOn, newStatus);
    }
}
