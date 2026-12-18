package pl.training.exercises.m3.ex04_returns_use_case.solution.adapter;

import java.math.BigDecimal;

import pl.training.exercises.m3.ex04_returns_use_case.Jdbc;
import pl.training.exercises.m3.ex04_returns_use_case.solution.core.ReturnRepository;

/** Adapter wyjściowy: zapis zwrotu przez SQL. */
public class JdbcReturnRepository implements ReturnRepository {
    private final Jdbc jdbc;

    public JdbcReturnRepository(Jdbc jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public long save(String orderId, BigDecimal refund) {
        return jdbc.insert("INSERT INTO returns (order_id, refund) VALUES (?, ?)", orderId, refund);
    }
}
