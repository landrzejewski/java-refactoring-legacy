package pl.training.workshop.m2.s01_testdoubles;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Miniaturowe asercje sceny (stabilne, nie zmieniamy ich w krokach).
 *
 * <p>Zwykła asercja JUnit przerywa test przy pierwszym błędzie. Tutaj zestaw testów ma być
 * uruchamiany wiele razy: na kodzie poprawnym i na wersjach z celowym błędem. Dlatego {@code equal}
 * niczego nie przerywa, tylko zapisuje nazwę niespełnionego oczekiwania. Pusta lista
 * {@link #failures()} znaczy „zestaw przepuszcza tę wersję”, a niepusta znaczy „zestaw ją zatrzymuje”.
 * Na tej różnicy opiera się test sceny, czyli „test testów”.
 */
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
