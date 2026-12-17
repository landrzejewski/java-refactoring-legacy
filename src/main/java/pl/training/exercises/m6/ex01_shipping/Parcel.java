package pl.training.exercises.m6.ex01_shipping;

/**
 * Paczka do wyceny - część kontraktu ćwiczenia. Nie zmieniaj tego typu: korzystają z niego testy.
 *
 * @param carrier        kod przewoźnika: "AUTOMAT", "KURIER", "EKSPRES" albo "POCZTA" (wielkość liter ma znaczenie)
 * @param weightGrams    waga w gramach
 * @param cashOnDelivery czy paczka jest wysyłana za pobraniem
 */
public record Parcel(String carrier, int weightGrams, boolean cashOnDelivery) {
}
