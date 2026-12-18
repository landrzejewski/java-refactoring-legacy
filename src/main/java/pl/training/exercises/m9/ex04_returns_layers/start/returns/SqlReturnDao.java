package pl.training.exercises.m9.ex04_returns_layers.start.returns;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** „Baza SQL” zwrotów - tu w pamięci: wiersze tabeli {@code returns} jako tekst. */
public class SqlReturnDao {
    private final List<String> rows = new ArrayList<>();

    /** {@code INSERT INTO returns(id, order_id, refund) VALUES (...)}; zwraca nadany numer. */
    public String insert(String orderId, BigDecimal refund) {
        String id = "ZW-" + (rows.size() + 1);
        rows.add(id + ";" + orderId + ";" + refund);
        return id;
    }

    public List<String> rows() {
        return List.copyOf(rows);
    }
}
