package pl.training.exercises.m4.ex02_parcel_cost;

import java.math.BigDecimal;

/**
 * Paczka do wyceny. {@code address} jest {@code null}, gdy klient odbiera paczkę w automacie paczkowym.
 * Kontrakt ćwiczenia - nie zmieniaj.
 */
public record Parcel(BigDecimal weightKg, int lengthCm, int widthCm, int heightCm, DeliveryAddress address) {
}
