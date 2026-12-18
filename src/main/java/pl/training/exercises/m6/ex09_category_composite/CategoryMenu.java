package pl.training.exercises.m6.ex09_category_composite;

/**
 * Kontrakt ćwiczenia: menu kategorii w sklepie. Nie zmieniaj go.
 */
public interface CategoryMenu {
    /** Drzewo kategorii: każda w osobnej linii, wcięcie dwie spacje na poziom, w nawiasie liczba produktów. */
    String render();

    /** Liczba produktów w kategorii o podanej ścieżce, łącznie z podkategoriami. Nieznana ścieżka daje 0. */
    int productCount(String path);
}
