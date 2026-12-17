package pl.training.exercises.m8.ex02_quotes;

import java.math.BigDecimal;

/**
 * Przesyłka do wyceny - część kontraktu ćwiczenia. Nie zmieniaj tego typu: korzystają z niego testy.
 *
 * @param type          "LETTER", "PARCEL" albo "PALLET"
 * @param declaredValue zadeklarowana wartość do ubezpieczenia; {@code null}, gdy brak
 */
public record Shipment(String type, int weightGrams, int lengthCm, int widthCm, int heightCm,
                       BigDecimal declaredValue) {
}
