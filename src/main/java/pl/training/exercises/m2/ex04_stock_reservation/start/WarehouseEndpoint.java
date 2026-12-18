package pl.training.exercises.m2.ex04_stock_reservation.start;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m2.ex04_stock_reservation.WarehouseRequests;

/**
 * Start: rezerwacja stanów magazynowych w jednej metodzie. Czyta i przepisuje {@code stock.csv}, dopisuje
 * {@code reservations.log}, a przy niskim stanie {@code alerts.log}. Uruchomić da się tylko w całości.
 */
public class WarehouseEndpoint implements WarehouseRequests {
    private final Path dir;
    private int seq;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public WarehouseEndpoint(Path dataDir) {
        this.dir = dataDir;
    }

    @Override
    public String handle(String request) {
        String[] p = request.split(";");
        if (p.length != 3 || !p[0].equals("RESERVE")) {
            return "ERR bad request";
        }
        int q = Integer.parseInt(p[2]);
        if (q <= 0) {
            return "ERR bad quantity";
        }
        try {
            List<String> lines = Files.readAllLines(dir.resolve("stock.csv"));
            List<String> out = new ArrayList<>();
            out.add(lines.get(0));
            Integer left = null;
            for (String line : lines.subList(1, lines.size())) {
                String[] f = line.split(";");
                if (f[0].equals(p[1])) {
                    int available = Integer.parseInt(f[1]);
                    if (available < q) {
                        return "ERR insufficient stock " + p[1] + " (" + available + ")";
                    }
                    left = available - q;
                    out.add(f[0] + ";" + left);
                } else {
                    out.add(line);
                }
            }
            if (left == null) {
                return "ERR unknown sku " + p[1];
            }
            Files.write(dir.resolve("stock.csv"), out);
            seq++;
            String id = "RES-" + seq;
            Files.writeString(dir.resolve("reservations.log"), id + ";" + p[1] + ";" + q + "\n",
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            if (left < 5) {
                Files.writeString(dir.resolve("alerts.log"), "LOW " + p[1] + " " + left + "\n",
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            }
            return "OK " + id + " " + left;
        } catch (IOException e) {
            return "ERR io " + e.getMessage();
        }
    }
}
