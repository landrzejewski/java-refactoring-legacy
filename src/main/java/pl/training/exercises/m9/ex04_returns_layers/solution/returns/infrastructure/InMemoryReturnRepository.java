package pl.training.exercises.m9.ex04_returns_layers.solution.returns.infrastructure;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m9.ex04_returns_layers.solution.returns.domain.ReturnRepository;
import pl.training.exercises.m9.ex04_returns_layers.solution.returns.domain.ReturnRequest;

/** Dawne {@code SqlReturnDao}: ten sam format wierszy tabeli {@code returns}, teraz za interfejsem dziedziny. */
public class InMemoryReturnRepository implements ReturnRepository {
    private final List<String> rows = new ArrayList<>();

    @Override
    public String nextId() {
        return "ZW-" + (rows.size() + 1);
    }

    @Override
    public void save(ReturnRequest request) {
        rows.add(request.id() + ";" + request.orderId() + ";" + request.refund());
    }

    public List<String> rows() {
        return List.copyOf(rows);
    }
}
