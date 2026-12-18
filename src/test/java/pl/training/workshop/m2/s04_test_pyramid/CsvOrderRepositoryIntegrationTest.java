package pl.training.workshop.m2.s04_test_pyramid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Test integracyjny repozytorium z prawdziwym plikiem (od kroku 3). Sprawdza to, czego test jednostkowy
 * z repozytorium w pamięci nie zobaczy: dokładny format pliku czytanego przez księgowość.
 *
 * <p>Uwaga na pułapkę: sam test „zapisz i odczytaj” ({@link #roundTrip()}) przejdzie także wtedy, gdy zapis
 * i odczyt zamienią kolumny w ten sam sposób. Dlatego {@link #fileFormatIsWhatAccountingReads()} porównuje
 * tekst pliku dosłownie (zob. {@code CsvColumnOrderTrapTest}).
 */
@Tag("integration")
abstract class CsvOrderRepositoryIntegrationTest {
    @TempDir
    Path dir;

    protected abstract OrderRepository newRepository(Path file);

    private Path file() {
        return dir.resolve("orders.csv");
    }

    @Test
    @DisplayName("format pliku: nagłówek id;email;total i kolumny w tej kolejności, kropka dziesiętna")
    void fileFormatIsWhatAccountingReads() throws IOException {
        checkFileFormat(newRepository(file()), file());
    }

    static void checkFileFormat(OrderRepository repository, Path file) throws IOException {
        repository.save(new PlacedOrder("ZAM-1", "jan@example.com", new BigDecimal("114.98")));
        assertEquals(List.of("id;email;total", "ZAM-1;jan@example.com;114.98"), Files.readAllLines(file));
    }

    @Test
    @DisplayName("zapis i odczyt: te same zamówienia w tej samej kolejności")
    void roundTrip() {
        checkRoundTrip(newRepository(file()));
    }

    static void checkRoundTrip(OrderRepository repository) {
        var first = new PlacedOrder("ZAM-1", "jan@example.com", new BigDecimal("114.98"));
        var second = new PlacedOrder("ZAM-2", "ewa@example.com", new BigDecimal("200.00"));
        repository.save(first);
        repository.save(second);
        assertEquals(List.of(first, second), repository.findAll());
    }

    @Test
    @DisplayName("istniejący plik z wczoraj: dopisuje bez drugiego nagłówka")
    void appendsToExistingFile() throws IOException {
        Files.writeString(file(), "id;email;total\nZAM-1;jan@example.com;114.98\n");
        OrderRepository repository = newRepository(file());
        repository.save(new PlacedOrder("ZAM-2", "ewa@example.com", new BigDecimal("134.99")));
        assertEquals(List.of("id;email;total", "ZAM-1;jan@example.com;114.98", "ZAM-2;ewa@example.com;134.99"),
                Files.readAllLines(file()));
        assertEquals(2, repository.findAll().size());
    }

    @Test
    @DisplayName("brak pliku: pusta lista, plik nie powstaje przy odczycie")
    void missingFileIsEmpty() {
        assertEquals(List.of(), newRepository(file()).findAll());
        assertFalse(Files.exists(file()));
    }
}
