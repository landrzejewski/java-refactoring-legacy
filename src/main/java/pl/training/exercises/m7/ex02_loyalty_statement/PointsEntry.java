package pl.training.exercises.m7.ex02_loyalty_statement;

import java.time.LocalDate;

/**
 * Wpis na koncie punktów: naliczenie (z datą wygaśnięcia) albo wykorzystanie ({@code expiresOn == null}).
 * Nie zmieniaj.
 */
public record PointsEntry(LocalDate date, EntryType type, int points, LocalDate expiresOn) {

    public static PointsEntry earned(String date, int points, String expiresOn) {
        return new PointsEntry(LocalDate.parse(date), EntryType.EARNED, points, LocalDate.parse(expiresOn));
    }

    public static PointsEntry redeemed(String date, int points) {
        return new PointsEntry(LocalDate.parse(date), EntryType.REDEEMED, points, null);
    }
}
