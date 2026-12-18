package pl.training.workshop.m4.s02_extract_variable_constant;

/** Klient z kontem lojalnościowym. Zamiast klienta może przyjść {@code null}: zakup bez logowania (gość). */
public record Customer(String name, int loyaltyPoints) {
}
