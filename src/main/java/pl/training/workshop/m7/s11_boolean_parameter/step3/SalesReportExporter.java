package pl.training.workshop.m7.s11_boolean_parameter.step3;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.GZIPOutputStream;

import pl.training.workshop.m7.s11_boolean_parameter.SalesRow;

/**
 * Krok 3: po przełączeniu ostatniego klienta stara metoda z flagami została usunięta (Safe Delete). Zostały dwie
 * metody nazwane według wariantu i typ {@link Header}.
 *
 * <p>W bibliotece używanej przez zewnętrznych klientów to usunięcie łamie zgodność źródłową i binarną, więc
 * trafiłoby do nowej wersji głównej (semver major), ogłoszonej z wyprzedzeniem.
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
