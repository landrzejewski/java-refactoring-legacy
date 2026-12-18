package pl.training.workshop.m3.s05_kiss;

import java.util.List;

/**
 * Stabilny kontrakt sceny: plan sali. Rzędy numerowane od 1, każdy rząd to napis, jeden znak na
 * miejsce: '.' wolne, 'X' zajęte, 'B' zablokowane (awaria), ' ' przejście.
 * <p>To jest złożoność istotna sceny: wolne jest tylko '.', a nie "wszystko poza X". Każda wersja
 * {@code SeatCounter} musi ją zachować.
 *
 * @param rows       rzędy od pierwszego do ostatniego (lista jest kopiowana)
 * @param vipFromRow od tego rzędu (włącznie) miejsca są VIP; wartość większa niż liczba rzędów
 *         znaczy "brak VIP", mniejsza niż 1 znaczy "cała sala VIP"
 */
public record Hall(List<String> rows, int vipFromRow) {
    public Hall {
        rows = List.copyOf(rows);
    }
}
