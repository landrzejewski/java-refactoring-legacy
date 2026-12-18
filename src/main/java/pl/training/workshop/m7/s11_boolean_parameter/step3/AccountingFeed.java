package pl.training.workshop.m7.s11_boolean_parameter.step3;

import java.util.List;

import pl.training.workshop.m7.s11_boolean_parameter.SalesRow;

/** Plik dla biura rachunkowego: skompresowany, z nagłówkiem. */
public class AccountingFeed {
    private final SalesReportExporter exporter;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public AccountingFeed(SalesReportExporter exporter) {
        this.exporter = exporter;
    }

    public byte[] feed(List<SalesRow> rows) {
        return exporter.exportCompressed(rows, Header.INCLUDED);
    }
}
