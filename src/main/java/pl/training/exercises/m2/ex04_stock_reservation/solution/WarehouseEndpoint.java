package pl.training.exercises.m2.ex04_stock_reservation.solution;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Map;

import pl.training.exercises.m2.ex04_stock_reservation.WarehouseRequests;

/**
 * Rozwiązanie: przypadek użycia składa regułę ({@link ReservationRules}, testy jednostkowe) i plik stanów
 * ({@link CsvStockFile}, test integracyjny). Z testów systemowych zostaje jeden test okablowania.
 */
public class WarehouseEndpoint implements WarehouseRequests {
    private final ReservationRules rules = new ReservationRules();
    private final CsvStockFile stockFile;
    private final Path dir;
    private int seq;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public WarehouseEndpoint(Path dataDir) {
        this.dir = dataDir;
        this.stockFile = new CsvStockFile(dataDir.resolve("stock.csv"));
    }

    @Override
    public String handle(String request) {
        String[] fields = request.split(";");
        if (fields.length != 3 || !fields[0].equals("RESERVE")) {
            return "ERR bad request";
        }
        String sku = fields[1];
        int requested = Integer.parseInt(fields[2]);
        if (requested <= 0) {
            return "ERR bad quantity";
        }
        try {
            Map<String, Integer> stock = stockFile.read();
            Integer available = stock.get(sku);
            if (available == null) {
                return "ERR unknown sku " + sku;
            }
            ReservationRules.Outcome outcome = rules.reserve(sku, available, requested);
            if (!outcome.accepted()) {
                return "ERR " + outcome.error();
            }
            stock.put(sku, outcome.remaining());
            stockFile.write(stock);
            String id = "RES-" + ++seq;
            append("reservations.log", id + ";" + sku + ";" + requested);
            if (outcome.lowStock()) {
                append("alerts.log", "LOW " + sku + " " + outcome.remaining());
            }
            return "OK " + id + " " + outcome.remaining();
        } catch (UncheckedIOException e) {
            return "ERR io " + e.getCause().getMessage();
        } catch (IOException e) {
            return "ERR io " + e.getMessage();
        }
    }

    private void append(String fileName, String line) throws IOException {
        Files.writeString(dir.resolve(fileName), line + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
