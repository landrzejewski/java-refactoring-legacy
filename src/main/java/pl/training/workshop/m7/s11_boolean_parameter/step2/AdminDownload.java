package pl.training.workshop.m7.s11_boolean_parameter.step2;

import java.util.List;

import pl.training.workshop.m7.s11_boolean_parameter.SalesRow;

/** Pobieranie raportu z panelu administratora: zwykły CSV z nagłówkiem, do otwarcia w arkuszu. */
public class AdminDownload {
    private final SalesReportExporter exporter;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public AdminDownload(SalesReportExporter exporter) {
        this.exporter = exporter;
    }

    public byte[] download(List<SalesRow> rows) {
        return exporter.exportPlain(rows, Header.INCLUDED);
    }
}
