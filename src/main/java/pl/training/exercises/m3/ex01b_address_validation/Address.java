package pl.training.exercises.m3.ex01b_address_validation;

/** Adres klienta. {@code taxId} to NIP albo numer VAT UE; może być {@code null}. Kontrakt - nie zmieniaj. */
public record Address(String street, String postalCode, String city, String country, String taxId) {
}
