package pl.training.workshop.m7.s11_boolean_parameter.start;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.GZIPOutputStream;

import pl.training.workshop.m7.s11_boolean_parameter.SalesRow;

/**
 * Start: eksport raportu sprzedaży do CSV sterowany dwiema flagami. Wywołanie {@code export(rows, true, false)}
 * nie mówi, co znaczą {@code true} i {@code false}, a zamiana argumentów miejscami się kompiluje.
 * Dwie flagi to cztery ścieżki do przetestowania.
 */
public class SalesReportExporter {

    /** Punkt wejścia używany przez testy - nie zmieniaj. */
    public SalesReportExporter() {
    }

    public byte[] export(List<SalesRow> rows, boolean compressed, boolean includeHeader) {
        StringBuilder csv = new StringBuilder();
        if (includeHeader) {
            csv.append("sku;quantity;revenue\n");
        }
        for (SalesRow row : rows) {
            csv.append(row.sku()).append(';').append(row.quantity()).append(';')
                    .append(row.revenue().toPlainString()).append('\n');
        }
        byte[] bytes = csv.toString().getBytes(StandardCharsets.UTF_8);
        if (compressed) {
            return gzip(bytes);
        }
        return bytes;
    }

    private static byte[] gzip(byte[] bytes) {
        var out = new ByteArrayOutputStream();
        try (var zip = new GZIPOutputStream(out)) {
            zip.write(bytes);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return out.toByteArray();
    }
}
