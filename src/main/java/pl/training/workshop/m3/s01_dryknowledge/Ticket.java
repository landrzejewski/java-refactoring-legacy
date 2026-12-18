package pl.training.workshop.m3.s01_dryknowledge;

import java.time.LocalTime;

/**
 * Stabilny kontrakt sceny: bilet, który {@code BoxOffice} sprzedaje albo przyjmuje do zwrotu. Testy
 * tworzą go tak samo dla start i każdego kroku, dlatego ten rekord nie zmienia się w żadnym kroku.
 * <p>Pola są zwykłymi napisami celowo: scena dotyczy DRY, a nie typów, więc nie odciągamy uwagi
 * zamianą napisów na enumy (to temat m6).
 *
 * @param format 2D, 3D albo IMAX; każdy inny napis liczony jest jak 2D
 * @param type   NORMAL, STUDENT, SENIOR albo CHILD; każdy inny napis liczony jest jak NORMAL
 * @param start  godzina rozpoczęcia seansu; przed 12:00 to seans poranny, 12:00 już nie
 */
public record Ticket(String format, String type, LocalTime start) {
}
