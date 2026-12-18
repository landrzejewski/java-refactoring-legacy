package pl.training.exercises.m7.ex13_first_bin;

/**
 * Lokacja magazynowa (regał-półka). {@code free} to liczba wolnych miejsc; {@code null} oznacza, że w lokacji
 * trwa inwentaryzacja i stanu nie wolno czytać - porównanie z ilością rzuca wtedy NPE. Kontrakt, nie zmieniaj.
 */
public record Bin(String code, Integer free) {
}
