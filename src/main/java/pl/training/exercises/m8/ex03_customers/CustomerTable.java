package pl.training.exercises.m8.ex03_customers;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Tabela {@code customers} w "bazie danych" - część kontraktu ćwiczenia. Nie zmieniaj tej klasy: korzystają z niej testy.
 * Wiersz to mapa kolumna -> wartość. Wiersze są żywe: zmiana mapy to UPDATE, usunięcie klucza z każdego wiersza
 * to usunięcie kolumny. Kilka wersji aplikacji może pracować na tej samej tabeli jednocześnie.
 */
public final class CustomerTable {

    private final List<Map<String, String>> rows = new ArrayList<>();

    public void insert(Map<String, String> row) {
        rows.add(new LinkedHashMap<>(row));
    }

    public List<Map<String, String>> rows() {
        return rows;
    }

    public Optional<Map<String, String>> findById(String id) {
        return rows.stream().filter(row -> id.equals(row.get("id"))).findFirst();
    }

    /** Sekwencja identyfikatorów: C1, C2, ... */
    public String nextId() {
        return "C" + (rows.size() + 1);
    }
}
