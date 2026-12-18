package pl.training.exercises.m7.ex03_return_request_handler;

import java.time.LocalDate;

/** Kontrakt ćwiczenia: przez ten interfejs testy rozmawiają ze start i z solution. Nie zmieniaj. */
public interface ReturnHandling {
    ReturnResult handle(ReturnRequest request, LocalDate today);
}
