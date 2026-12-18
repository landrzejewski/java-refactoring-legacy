package pl.training.workshop.m7.s11_boolean_parameter.step2;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.GZIPOutputStream;

import pl.training.workshop.m7.s11_boolean_parameter.SalesRow;

/**
 * Krok 2: stara metoda jest przestarzała ({@code forRemoval = true}, z datą końca okresu przejściowego).
 * Kompilator wskazuje miejsca, które jeszcze jej używają. Klienci przełączani są pojedynczo, każdy w osobnym commicie.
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

    /**
     * @deprecated flagi w parametrach. Zamiast {@code export(rows, c, h)} wołaj {@link #exportCompressed} albo
     * {@link #exportPlain} z {@link Header}. Okres przejściowy kończy się 2026-06-30: wtedy metoda zostanie usunięta.
     */
    @Deprecated(since = "2026-03", forRemoval = true)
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
