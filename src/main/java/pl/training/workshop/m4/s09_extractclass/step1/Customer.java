package pl.training.workshop.m4.s09_extractclass.step1;

/**
 * Krok 1 (ZŁY WYNIK POŚREDNI, celowo): klient jako sam worek danych.
 *
 * <p>Rekord ma tylko akcesory. Cała wiedza o tym, jak przedstawić klienta (normalizacja e-maila,
 * format telefonu), nadal siedzi w Booking. To typowy skutek Extract Class zatrzymanego
 * po przeniesieniu pól: o jedną klasę więcej i żadnej nowej odpowiedzialności.
 */
public record Customer(String name, String email, String phone) {
}
