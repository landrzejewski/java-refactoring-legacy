package pl.training.workshop.m7.s00_contract.start;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m7.s00_contract.OrderLineImport;
import pl.training.workshop.m7.s00_contract.RawLine;

/**
 * Start: import linii zamówienia hurtowego. Kod działa, ale jest nieczytelny: skrótowe nazwy, walidacja
 * wpleciona w pętlę kopiującą, parser CSV z własną kopią walidacji.
 *
 * <p>Zachowanie, na którym polegają klienci (prawo Hyruma), choć nikt go nie zapisał:
 * <ul>
 *   <li>pusty element ({@code null}, np. pusty wiersz formularza) jest pomijany;</li>
 *   <li>zwrócona lista jest modyfikowalna - panel hurtowni dopisuje do niej linie rabatowe;</li>
 *   <li>ilość jest sprawdzana przed SKU, więc dla linii łamiącej obie reguły komunikat dotyczy ilości;</li>
 *   <li>suma jest liczona w {@code double} i zaokrąglana przez {@code Math.round}.</li>
 * </ul>
 */
public class OrderLineImporter implements OrderLineImport {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderLineImporter() {
    }

    @Override
    public List<RawLine> importLines(List<RawLine> lines) {
        List<RawLine> tmp = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            RawLine l = lines.get(i);
            if (l == null) {
                continue;
            }
            if (l.quantity() <= 0) {
                throw new IllegalArgumentException("line " + (i + 1) + ": quantity must be positive");
            }
            if (l.sku() == null || l.sku().isBlank()) {
                throw new IllegalArgumentException("line " + (i + 1) + ": sku is required");
            }
            tmp.add(l);
        }
        return tmp;
    }

    @Override
    public List<RawLine> importLines(String csv) {
        List<RawLine> res = new ArrayList<>();
        for (String r : csv.split("\n")) {
            String[] c = r.split(";", -1);
            res.add(new RawLine(c[0].trim(), Integer.parseInt(c[1].trim()), Double.parseDouble(c[2].trim())));
        }
        for (int i = 0; i < res.size(); i++) {
            RawLine l = res.get(i);
            if (l.quantity() <= 0) {
                throw new IllegalArgumentException("line " + (i + 1) + ": quantity must be positive");
            }
            if (l.sku().isBlank()) {
                throw new IllegalArgumentException("line " + (i + 1) + ": sku is required");
            }
        }
        return res;
    }

    @Override
    public double totalOf(List<RawLine> lines) {
        double s = 0;
        for (RawLine l : lines) {
            if (l != null) {
                s += l.quantity() * l.unitPrice();
            }
        }
        return Math.round(s * 100) / 100.0;
    }
}
