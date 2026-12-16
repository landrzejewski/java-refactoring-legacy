package pl.training.workshop.m2.s01_testdoubles;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Miniaturowe asercje (stabilne): zamiast przerywać test, zbierają nazwy niespełnionych oczekiwań. */
public final class Checks {
    private final List<String> failures = new ArrayList<>();

    public void equal(String name, Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            failures.add(name);
        }
    }

    public List<String> failures() {
        return List.copyOf(failures);
    }
}
