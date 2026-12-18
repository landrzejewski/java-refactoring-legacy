package pl.training.workshop.m6.s15a_collecting_parameter;

/**
 * Kontrakt sceny: walidacja zamówienia. Zwraca {@code "OK"} albo listę błędów oddzielonych {@code ", "}.
 * Nie zmieniaj go - refaktoryzacja dzieje się w {@code OrderValidator} w pakietach wariantów.
 */
public interface OrderValidation {
    String validate(Order order);
}
