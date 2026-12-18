package pl.training.exercises.m6.ex09_category_composite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Zachowanie menu kategorii zapisane przed refaktoryzacją. Wspólne dla start (Twój kod) i solution. */
abstract class CategoryMenuContractTest {
    static final List<CatalogEntry> CATALOG = List.of(
            new CatalogEntry("PHONE-1", "Electronics/Phones"),
            new CatalogEntry("CASE-1", "Electronics/Phones/Cases"),
            new CatalogEntry("CABLE-1", "Electronics/Cables"),
            new CatalogEntry("BOOK-1", "Books"),
            new CatalogEntry("MUG-1", null),
            new CatalogEntry("CASE-2", "Electronics/Phones/Cases"));

    protected abstract CategoryMenu newMenu(List<CatalogEntry> entries);

    private CategoryMenu menu() {
        return newMenu(CATALOG);
    }

    @Nested
    @DisplayName("menu")
    class Render {
        @Test
        @DisplayName("kategorie alfabetycznie, wcięcie na poziom, liczba produktów z podkategoriami")
        void rendersTree() {
            assertEquals("""
                    Books (1)
                    Electronics (4)
                      Cables (1)
                      Phones (3)
                        Cases (2)
                    Uncategorized (1)
                    """, menu().render());
        }

        @Test
        @DisplayName("pusty katalog daje puste menu")
        void emptyCatalogGivesEmptyMenu() {
            assertEquals("", newMenu(List.of()).render());
        }
    }

    @Nested
    @DisplayName("liczba produktów")
    class Count {
        @Test
        @DisplayName("kategoria liczy produkty swoje i podkategorii")
        void countsIncludeSubcategories() {
            assertEquals(4, menu().productCount("Electronics"));
            assertEquals(3, menu().productCount("Electronics/Phones"));
            assertEquals(2, menu().productCount("Electronics/Phones/Cases"));
        }

        @Test
        @DisplayName("produkt bez kategorii trafia do Uncategorized")
        void productWithoutCategoryIsUncategorized() {
            assertEquals(1, menu().productCount("Uncategorized"));
        }

        /** Łapie: porównanie prefiksów bez separatora ({@code startsWith(path)}) - „Phone” to nie „Phones”. */
        @Test
        @DisplayName("prefiks nazwy to nie kategoria nadrzędna: Electronics/Phone daje 0")
        void namePrefixIsNotParent() {
            assertEquals(0, menu().productCount("Electronics/Phone"));
        }

        @Test
        @DisplayName("nieznana i pusta ścieżka dają 0")
        void unknownPathGivesZero() {
            assertEquals(0, menu().productCount("Garden"));
            assertEquals(0, menu().productCount(""));
        }

        /** Łapie: {@code path.split("/")}, które po cichu gubi końcowy pusty segment i znajduje „Phones”. */
        @Test
        @DisplayName("pytanie o ścieżkę z końcowym ukośnikiem daje 0, a nie liczbę dla Phones")
        void trailingSlashQueryGivesZero() {
            assertEquals(0, menu().productCount("Electronics/Phones/"));
        }
    }

    @Nested
    @DisplayName("pusty segment ścieżki: błąd zamiast pominięcia")
    class EmptySegment {
        private void assertRejected(String path) {
            var entries = List.of(new CatalogEntry("BOOK-1", "Books"), new CatalogEntry("X-1", path));
            var error = assertThrows(IllegalArgumentException.class, () -> newMenu(entries));
            assertEquals("empty segment in category path '" + path + "' (SKU X-1)", error.getMessage());
        }

        @Test
        @DisplayName("podwójny ukośnik")
        void doubleSlashIsRejected() {
            assertRejected("Electronics//Cases");
        }

        /** Łapie: konwerter na {@code split("/")} - końcowy pusty segment znika i produkt ląduje w „Phones”. */
        @Test
        @DisplayName("końcowy ukośnik")
        void trailingSlashIsRejected() {
            assertRejected("Electronics/Phones/");
        }

        @Test
        @DisplayName("początkowy ukośnik")
        void leadingSlashIsRejected() {
            assertRejected("/Books");
        }

        @Test
        @DisplayName("pusta ścieżka")
        void emptyPathIsRejected() {
            assertRejected("");
        }
    }
}
