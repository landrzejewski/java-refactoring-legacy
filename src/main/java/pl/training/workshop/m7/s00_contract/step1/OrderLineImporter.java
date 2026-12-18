package pl.training.workshop.m7.s00_contract.step1;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m7.s00_contract.OrderLineImport;
import pl.training.workshop.m7.s00_contract.RawLine;

/**
 * Krok 1: prawdziwa refaktoryzacja - Rename i Extract Method wykonane w IDE.
 *
 * <p>Zmieniły się tylko nazwy lokalne i powstała metoda {@link #requireValid}. Pętla kopiująca, pomijanie
 * {@code null}, kolejność sprawdzeń i arytmetyka w {@code double} zostały dosłownie takie same,
 * bo każda z tych rzeczy należy do kontraktu (slajd „Zmiany zachowania ukryte w porządkowaniu”).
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

    @Override
    public List<RawLine> importLines(String csv) {
        List<RawLine> parsed = new ArrayList<>();
        for (String row : csv.split("\n")) {
            String[] columns = row.split(";", -1);
            parsed.add(new RawLine(columns[0].trim(), Integer.parseInt(columns[1].trim()),
                    Double.parseDouble(columns[2].trim())));
        }
        for (int i = 0; i < parsed.size(); i++) {
            RawLine line = parsed.get(i);
            if (line.quantity() <= 0) {
                throw new IllegalArgumentException("line " + (i + 1) + ": quantity must be positive");
            }
            if (line.sku().isBlank()) {
                throw new IllegalArgumentException("line " + (i + 1) + ": sku is required");
            }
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
