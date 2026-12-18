package pl.training.exercises.m7.ex03_return_request_handler;

import java.time.LocalDate;
import java.util.List;

/** Zgłoszenie zwrotu towaru. Nie zmieniaj. */
public record ReturnRequest(String orderId, String customerEmail, LocalDate deliveredOn, List<ReturnedItem> items) {
}
