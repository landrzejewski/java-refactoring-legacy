package pl.training.workshop.m9.s04_layers.step2.orders.infrastructure;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** „Baza SQL” zamówień - tu w pamięci: wiersze tabeli {@code orders} jako tekst. */
public class SqlOrderDao {
    private final List<String> rows = new ArrayList<>();

    /** {@code INSERT INTO orders(id, customer_id, total) VALUES (...)}; zwraca nadany numer. */
    public String insert(String customerId, BigDecimal total) {
        String id = "ZAM-" + (rows.size() + 1);
        rows.add(id + ";" + customerId + ";" + total);
        return id;
    }

    public List<String> rows() {
        return List.copyOf(rows);
    }
}
