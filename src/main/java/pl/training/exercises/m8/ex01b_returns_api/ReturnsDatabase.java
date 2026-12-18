package pl.training.exercises.m8.ex01b_returns_api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Wspólne dane zwrotów i dziennik dostępu (która obsługa wykonała operację). */
public final class ReturnsDatabase {
    private final Map<String, ReturnRow> returns = new LinkedHashMap<>();
    private final List<String> accessLog = new ArrayList<>();
    private int sequence;

    public String nextReturnId() {
        sequence++;
        return "RET-" + sequence;
    }

    public void save(ReturnRow row) {
        returns.put(row.id(), row);
    }

    public Optional<ReturnRow> find(String id) {
        return Optional.ofNullable(returns.get(id));
    }

    public void logAccess(String handler, String operation) {
        accessLog.add(handler + " " + operation);
    }

    public List<String> accessLog() {
        return List.copyOf(accessLog);
    }
}
