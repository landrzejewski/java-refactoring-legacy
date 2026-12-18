package pl.training.workshop.m7.s00_contract.start;

import java.util.List;
import java.util.Locale;

import pl.training.workshop.m7.s00_contract.RawLine;

/** Stary klient: formularz wysyłki pliku CSV w panelu hurtowni. Woła tekstowy punkt wejścia importera. */
class CsvUpload {
    private final OrderLineImporter importer = new OrderLineImporter();

    String upload(String csv) {
        List<RawLine> lines = importer.importLines(csv);
        return lines.size() + " lines, total " + String.format(Locale.ROOT, "%.2f", importer.totalOf(lines));
    }
}
