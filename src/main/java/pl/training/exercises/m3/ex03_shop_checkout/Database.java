package pl.training.exercises.m3.ex03_shop_checkout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Imitacja sterownika bazy SQL - część kontraktu, traktuj ją jak bibliotekę zewnętrzną i nie zmieniaj jej.
 * Wiersz to {@code Object[]}, a pierwsza kolumna jest kluczem.
 *
 * <ul>
 *   <li>tabela {@code products}: [sku (String), nazwa (String), cena (BigDecimal)]</li>
 *   <li>tabela {@code orders}: [numer (String), email (String), liczba sztuk (Integer), do zaplaty (BigDecimal)]</li>
 * </ul>
 */
public final class Database {

    private final Map<String, List<Object[]>> tables = new HashMap<>();
    private final Map<String, Long> sequences = new HashMap<>();

    public void insert(String table, Object... row) {
        tables.computeIfAbsent(table, name -> new ArrayList<>()).add(row.clone());
    }

    /** Wiersz o podanym kluczu albo {@code null}, gdy go nie ma. */
    public Object[] selectById(String table, Object id) {
        for (Object[] row : tables.getOrDefault(table, List.of())) {
            if (row[0].equals(id)) {
                return row.clone();
            }
        }
        return null;
    }

    public List<Object[]> selectAll(String table) {
        List<Object[]> copy = new ArrayList<>();
        for (Object[] row : tables.getOrDefault(table, List.of())) {
            copy.add(row.clone());
        }
        return copy;
    }

    /** Kolejna wartość sekwencji: 1, 2, 3... */
    public long nextId(String sequence) {
        return sequences.merge(sequence, 1L, Long::sum);
    }
}
