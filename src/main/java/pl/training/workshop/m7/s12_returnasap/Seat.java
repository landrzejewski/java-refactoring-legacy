package pl.training.workshop.m7.s12_returnasap;

/**
 * Stabilny kontrakt sceny: miejsce w sali.
 *
 * label może być null (miejsce bez etykiety). Start zwraca wtedy pusty wynik,
 * więc każdy krok musi zrobić to samo.
 */
public record Seat(String label, int row, boolean taken) {
}
