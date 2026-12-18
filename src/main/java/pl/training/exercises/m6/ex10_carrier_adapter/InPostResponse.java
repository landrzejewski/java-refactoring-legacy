package pl.training.exercises.m6.ex10_carrier_adapter;

/** Odpowiedź API InPost: {@code code == 0} i numer przesyłki albo kod błędu i {@code null}. */
public record InPostResponse(int code, String trackingNumber) {
}
