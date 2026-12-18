package pl.training.workshop.m3.s12_cleanarchitecture;

import java.util.ArrayList;
import java.util.List;

/**
 * Świat zewnętrzny sceny (stabilny): "baza danych" z wierszami {@code Object[]}. Niedostępna baza
 * rzuca {@link IllegalStateException} przy zapisie.
 * <p>To mechanizm, a nie polityka. Jest taki sam w start i każdym kroku. Scena zmienia tylko to, kto
 * go zna: na początku przypadek użycia, na końcu wyłącznie adapter i composition root.
 */
public final class RowStore {
    private final boolean available;
    private final List<Object[]> rows = new ArrayList<>();

    public RowStore(boolean available) {
        this.available = available;
    }

    /** Zapisuje wiersz i zwraca wygenerowany identyfikator R-n. */
    public String insert(Object[] columns) {
        if (!available) {
            throw new IllegalStateException("baza niedostepna");
        }
        rows.add(columns.clone());
        return "R-" + rows.size();
    }

    public List<String> dump() {
        List<String> result = new ArrayList<>();
        for (Object[] row : rows) {
            StringBuilder line = new StringBuilder();
            for (Object column : row) {
                line.append(line.isEmpty() ? "" : ";").append(column);
            }
            result.add(line.toString());
        }
        return result;
    }
}
