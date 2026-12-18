package pl.training.workshop.m7.s06_parameterobject.start;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Start: dwie metody planera przyjmują tę samą czwórkę parametrów:
 * screeningId, date, hall, format.
 *
 * Co jest nie tak: ta czwórka zawsze podróżuje razem i znaczy jedno pojęcie z domeny,
 * "termin seansu w sali", ale w kodzie nie ma ono nazwy ani typu (zlepek danych, Data Clump).
 * Sprawdzanie sali i formatu siedzi tylko w ticketPrice(), a describe() przyjmuje wszystko.
 *
 * Dlaczego to boli: przy wywołaniu łatwo zamienić kolejność argumentów tego samego typu.
 * Każda nowa metoda z tą czwórką musi pamiętać o walidacji albo ją pominie.
 * Opis terminu i reguły poprawności są rozsiane po planerze, a nie przy danych, których dotyczą.
 */
public final class ScreeningPlanner {
    public String describe(String screeningId, LocalDate date, int hall, String format) {
        return screeningId + " " + date + " sala " + hall + " (" + format + ")";
    }

    public BigDecimal ticketPrice(String screeningId, LocalDate date, int hall, String format) {
        if (hall < 1 || hall > 8) {
            throw new IllegalArgumentException("nie ma sali " + hall + " (" + screeningId + ")");
        }
        return switch (format) {
            case "2D" -> new BigDecimal("25.00");
            case "3D" -> new BigDecimal("32.00");
            case "IMAX" -> new BigDecimal("40.00");
            default -> throw new IllegalArgumentException(
                    "nieznany format " + format + " (" + screeningId + ")");
        };
    }
}
