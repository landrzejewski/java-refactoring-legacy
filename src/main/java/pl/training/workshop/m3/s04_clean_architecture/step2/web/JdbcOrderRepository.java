package pl.training.workshop.m3.s04_clean_architecture.step2.web;

import java.math.BigDecimal;

import pl.training.workshop.m3.s04_clean_architecture.Jdbc;

/** Adapter wyjściowy: port {@link OrderRepository} przez SQL. */
public class JdbcOrderRepository implements OrderRepository {
    private final Jdbc jdbc;

    public JdbcOrderRepository(Jdbc jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public long save(String email, BigDecimal total) {
        return jdbc.insert("INSERT INTO orders (email, total) VALUES (?, ?)", email, total);
    }
}
