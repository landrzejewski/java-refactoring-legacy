package pl.training.workshop.m7.s00_contract.step2;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m7.s00_contract.OrderLineImport;
import pl.training.workshop.m7.s00_contract.RawLine;

/**
 * Krok 2: okres przejściowy dla tekstowego punktu wejścia.
 *
 * <p>Nowa metoda {@link #parse} tylko zamienia tekst na linie. Stara {@link #importLines(String)} deleguje do
 * {@code parse} i {@link #importLines(List)}, więc walidacja ma jedno miejsce. Stara metoda jest
 * przestarzała: kompilator wskaże każdego klienta, który jeszcze z niej korzysta ({@code CsvUpload}).
 */
public class OrderLineImporter implements OrderLineImport {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderLineImporter() {
    }

    @Override
    public List<RawLine> importLines(List<RawLine> lines) {
        List<RawLine> accepted = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            RawLine line = lines.get(i);
            if (line == null) {
                continue;
            }
            requireValid(i + 1, line);
            accepted.add(line);
        }
        return accepted;
    }

    // kolejność sprawdzeń jest częścią kontraktu: dla linii łamiącej obie reguły klient dostaje komunikat o ilości
    private static void requireValid(int lineNumber, RawLine line) {
        if (line.quantity() <= 0) {
            throw new IllegalArgumentException("line " + lineNumber + ": quantity must be positive");
        }
        if (line.sku() == null || line.sku().isBlank()) {
            throw new IllegalArgumentException("line " + lineNumber + ": sku is required");
        }
    }

    /**
     * Stary punkt wejścia, zachowany na okres przejściowy.
     *
     * @deprecated użyj {@code importLines(parse(csv))}. Okres przejściowy kończy się 2027-03-31: wtedy ostatni
     *     klient ({@code CsvUpload}) jest przełączony, a ta metoda znika operacją Safe Delete.
     */
    @Deprecated(since = "2026-12", forRemoval = true)
    @Override
    public List<RawLine> importLines(String csv) {
        return importLines(parse(csv));
    }

    /** Zamienia tekst CSV na linie, bez walidacji. Walidacja ma jedno miejsce: {@link #importLines(List)}. */
    public List<RawLine> parse(String csv) {
        List<RawLine> parsed = new ArrayList<>();
        for (String row : csv.split("\n")) {
            String[] columns = row.split(";", -1);
            parsed.add(new RawLine(columns[0].trim(), Integer.parseInt(columns[1].trim()),
                    Double.parseDouble(columns[2].trim())));
        }
        return parsed;
    }

    @Override
    public double totalOf(List<RawLine> lines) {
        double sum = 0;
        for (RawLine line : lines) {
            if (line != null) {
                sum += line.quantity() * line.unitPrice();
            }
        }
        return Math.round(sum * 100) / 100.0;
    }
}
