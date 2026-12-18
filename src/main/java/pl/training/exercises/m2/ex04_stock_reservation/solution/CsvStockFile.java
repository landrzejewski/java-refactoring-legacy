package pl.training.exercises.m2.ex04_stock_reservation.solution;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Plik stanów {@code stock.csv}: nagłówek i wiersze {@code sku;available}. Kolejność wierszy po zapisie musi
 * zostać ta sama (plik porównuje inwentaryzacja), dlatego {@link LinkedHashMap}, a nie {@code HashMap}.
 */
public final class CsvStockFile {
    private final Path file;

    public CsvStockFile(Path file) {
        this.file = file;
    }

    public Map<String, Integer> read() {
        try {
            List<String> lines = Files.readAllLines(file);
            Map<String, Integer> stock = new LinkedHashMap<>();
            for (String line : lines.subList(1, lines.size())) {
                String[] fields = line.split(";");
                stock.put(fields[0], Integer.parseInt(fields[1]));
            }
            return stock;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public void write(Map<String, Integer> stock) {
        try {
            String header = Files.readAllLines(file).get(0);
            List<String> lines = new ArrayList<>();
            lines.add(header);
            stock.forEach((sku, available) -> lines.add(sku + ";" + available));
            Files.write(file, lines);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
