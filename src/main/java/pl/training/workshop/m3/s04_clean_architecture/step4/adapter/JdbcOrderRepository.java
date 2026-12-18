package pl.training.workshop.m3.s04_clean_architecture.step4.adapter;

import java.math.BigDecimal;

import pl.training.workshop.m3.s04_clean_architecture.Jdbc;
import pl.training.workshop.m3.s04_clean_architecture.step4.core.OrderRepository;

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
