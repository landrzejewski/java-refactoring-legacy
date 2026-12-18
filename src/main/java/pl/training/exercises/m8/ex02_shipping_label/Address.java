package pl.training.exercises.m8.ex02_shipping_label;

/** Adres odbiorcy. {@code countryCode} to kod ISO, np. {@code PL}, {@code CZ}. */
public record Address(String street, String postalCode, String city, String countryCode) {
}
