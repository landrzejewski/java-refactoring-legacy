package pl.training.workshop.m6.s15a_collecting_parameter;

/** Adres dostawy. Kod pocztowy w formacie {@code NN-NNN}. */
public record Address(String street, String postalCode) {
}
