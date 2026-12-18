package pl.training.workshop.m7.s11_boolean_parameter.step3;

import java.util.List;

import pl.training.workshop.m7.s11_boolean_parameter.SalesRow;

/** Nocne archiwum sprzedaży: skompresowane, bez nagłówka (archiwizator dokleja pliki jeden za drugim). */
public class DailySalesArchive {
    private final SalesReportExporter exporter;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public DailySalesArchive(SalesReportExporter exporter) {
        this.exporter = exporter;
    }

    public byte[] archive(List<SalesRow> rows) {
        return exporter.exportCompressed(rows, Header.EXCLUDED);
    }
}
