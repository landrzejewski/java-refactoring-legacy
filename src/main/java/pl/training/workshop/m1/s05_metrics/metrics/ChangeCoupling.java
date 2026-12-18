package pl.training.workshop.m1.s05_metrics.metrics;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Współzmienność (change coupling, slajd 1.5): pliki regularnie zmieniane w tych samych commitach. Wykrywa
 * zależność, której nie widać w importach - np. dwie kopie tej samej reguły albo wspólny format danych.
 *
 * <p>Stopień sprzężenia = wspólne commity / średnia liczba zmian obu plików (miara Tornhilla).
 */
public final class ChangeCoupling {

    /** Para sprzężonych plików ({@code first} &lt; {@code second} alfabetycznie). */
    public record CoupledPair(String first, String second, int sharedCommits, double degree) {
    }

    private ChangeCoupling() {
    }

    public static List<CoupledPair> from(String gitLog, int minSharedCommits, double minDegree) {
        List<Set<String>> commits = GitLog.commits(gitLog);
        Map<String, Integer> revisions = new TreeMap<>();
        Map<String, Integer> shared = new TreeMap<>();
        for (Set<String> commit : commits) {
            List<String> files = new ArrayList<>(new TreeSet<>(commit));
            files.forEach(file -> revisions.merge(file, 1, Integer::sum));
            for (int i = 0; i < files.size(); i++) {
                for (int j = i + 1; j < files.size(); j++) {
                    shared.merge(files.get(i) + "\n" + files.get(j), 1, Integer::sum);
                }
            }
        }
        List<CoupledPair> pairs = new ArrayList<>();
        shared.forEach((key, count) -> {
            String[] files = key.split("\n");
            double average = (revisions.get(files[0]) + revisions.get(files[1])) / 2.0;
            double degree = count / average;
            if (count >= minSharedCommits && degree >= minDegree) {
                pairs.add(new CoupledPair(files[0], files[1], count, degree));
            }
        });
        pairs.sort(Comparator.comparingDouble(CoupledPair::degree).reversed());
        return pairs;
    }
}
