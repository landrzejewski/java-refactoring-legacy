package pl.training.workshop.m7.s00_contract.step2;

import java.util.List;
import java.util.Locale;

import pl.training.workshop.m7.s00_contract.RawLine;

/**
 * Stary klient: formularz wysyłki pliku CSV w panelu hurtowni. Nadal woła przestarzały punkt wejścia,
 * więc kompilator ostrzega o tym miejscu - celowo, bez {@code @SuppressWarnings}. Przełączenie na
 * {@code importLines(parse(csv))} to osobny commit przed końcem okresu przejściowego (2027-03-31).
 */
class CsvUpload {
    private final OrderLineImporter importer = new OrderLineImporter();

    String upload(String csv) {
        List<RawLine> lines = importer.importLines(csv);
        return lines.size() + " lines, total " + String.format(Locale.ROOT, "%.2f", importer.totalOf(lines));
    }
}
