package pl.training.workshop.m3.s11_dip;

import java.time.LocalDateTime;

/**
 * Stabilny kontrakt sceny: rezerwacja do potwierdzenia. Wspólna dla start i wszystkich kroków,
 * dlatego leży poza pakietami {@code app} i {@code infra}.
 *
 * @param email adres klienta, na który idzie potwierdzenie
 * @param title tytuł filmu
 * @param start data i godzina seansu
 * @param seats liczba miejsc; mniej niż 1 to błąd rezerwacji
 */
public record Reservation(String email, String title, LocalDateTime start, int seats) {
}
