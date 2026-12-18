package pl.training.workshop.m7.s11_boolean_parameter.step1;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.GZIPOutputStream;

import pl.training.workshop.m7.s11_boolean_parameter.SalesRow;

/**
 * Krok 1: obok starej metody pojawiły się nowe, nazwane według wariantu. Flaga {@code compressed} wybierała
 * wariant działania, więc zamienia się w dwie metody. Flaga {@code includeHeader} opisuje pojęcie z dziedziny,
 * więc zamienia się w typ {@link Header}. Stara metoda tylko tłumaczy flagi na nowe wywołania.
 */
public class SalesReportExporter {

    /** Punkt wejścia używany przez testy - nie zmieniaj. */
    public SalesReportExporter() {
    }

    public byte[] exportCompressed(List<SalesRow> rows, Header header) {
        return gzip(csv(rows, header));
    }

    public byte[] exportPlain(List<SalesRow> rows, Header header) {
        return csv(rows, header);
    }

    public byte[] export(List<SalesRow> rows, boolean compressed, boolean includeHeader) {
        Header header = includeHeader ? Header.INCLUDED : Header.EXCLUDED;
        return compressed ? exportCompressed(rows, header) : exportPlain(rows, header);
    }

    private static byte[] csv(List<SalesRow> rows, Header header) {
        StringBuilder csv = new StringBuilder();
        if (header == Header.INCLUDED) {
            csv.append("sku;quantity;revenue\n");
        }
        for (SalesRow row : rows) {
            csv.append(row.sku()).append(';').append(row.quantity()).append(';')
                    .append(row.revenue().toPlainString()).append('\n');
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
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
