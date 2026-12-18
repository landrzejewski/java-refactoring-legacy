package pl.training.exercises.m1.ex04_shipment_address.solution;

/**
 * Adres przesyłki - obiekt parametru zamiast trzech napisów obok siebie. Bez walidacji w konstruktorze:
 * przeniesienie sprawdzania kodu pocztowego tutaj zmieniłoby kolejność błędów (najpierw waga, potem kod).
 */
public record Address(String street, String city, String zip) {
}
