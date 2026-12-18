package pl.training.workshop.m2.s04_test_pyramid;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.opentest4j.AssertionFailedError;

/**
 * Pułapka ze slajdu 2.4 („Rodzaje testów według zakresu”, kolumna „czego nie wykryje”): zamienione kolumny CSV.
 * Fake w pamięci i test „zapisz i odczytaj” przechodzą, dopiero porównanie tekstu pliku wykrywa błąd.
 */
@DisplayName("m2/s04 pułapka: zamienione kolumny CSV")
final class CsvColumnOrderTrapTest {
    @TempDir
    Path dir;

    @Test
    @DisplayName("fake w pamięci nie ma kolumn - test komponentu z fake'iem jest zielony niezależnie od formatu")
    void fakeHasNoColumns() {
        CsvOrderRepositoryIntegrationTest.checkRoundTrip(new InMemoryOrderRepository());
    }

    @Test
    @DisplayName("test „zapisz i odczytaj” na błędnym repozytorium: ZIELONY - zapis i odczyt mylą się tak samo")
    void roundTripDoesNotSeeSwappedColumns() {
        CsvOrderRepositoryIntegrationTest.checkRoundTrip(new SwappedColumnsCsvRepository(dir.resolve("orders.csv")));
    }

    @Test
    @DisplayName("test formatu pliku na błędnym repozytorium: CZERWONY - wykrywa zamianę kolumn")
    void fileFormatCatchesSwappedColumns() {
        Path file = dir.resolve("orders.csv");
        assertThrows(AssertionFailedError.class, () -> CsvOrderRepositoryIntegrationTest.checkFileFormat(
                new SwappedColumnsCsvRepository(file), file));
    }
}
