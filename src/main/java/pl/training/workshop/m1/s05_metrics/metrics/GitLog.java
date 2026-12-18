package pl.training.workshop.m1.s05_metrics.metrics;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Wynik {@code git log --since="12 months ago" --name-only --format="commit %h"} jako lista commitów
 * (zbiorów plików). Linie {@code commit ...} zaczynają commit, puste linie się pomija.
 */
final class GitLog {

    private GitLog() {
    }

    static List<Set<String>> commits(String log) {
        List<Set<String>> commits = new ArrayList<>();
        Set<String> current = null;
        for (String line : log.lines().map(String::strip).toList()) {
            if (line.startsWith("commit ")) {
                current = new LinkedHashSet<>();
                commits.add(current);
            } else if (!line.isEmpty()) {
                if (current == null) {
                    throw new IllegalArgumentException("plik przed pierwszym commitem: " + line);
                }
                current.add(line);
            }
        }
        return commits;
    }
}
