package pl.training.exercises.m2.ex04_stock_reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import pl.training.exercises.m2.ex04_stock_reservation.solution.CsvStockFile;

/**
 * Test integracyjny pliku stanów z prawdziwym plikiem. Łapie przepisanie wierszy w innej kolejności
 * (np. {@code HashMap} albo {@code TreeMap} zamiast {@code LinkedHashMap}) - fake w pamięci tego nie zobaczy.
 */
@Tag("integration")
@DisplayName("m2/ex04 solution - test integracyjny stock.csv")
final class SolutionStockFileTest {
    @TempDir
    Path dir;

    @Test
    @DisplayName("odczyt i zapis zachowują nagłówek i kolejność wierszy")
    void rowOrderPreserved() throws IOException {
        Path file = dir.resolve("stock.csv");
        Files.write(file, WarehouseEndpointTest.STOCK);
        var stockFile = new CsvStockFile(file);
        Map<String, Integer> stock = stockFile.read();
        stock.put("A-100", 9);
        stockFile.write(stock);
        assertEquals(List.of("sku;available", "C-300;3", "A-100;9", "B-200;6", "D-400;40"), Files.readAllLines(file));
    }
}
