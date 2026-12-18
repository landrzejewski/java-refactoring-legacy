package pl.training.support;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Najprostsza analiza zależności między modułami bez bibliotek - na potrzeby testów architektury
 * w scenach i ćwiczeniach (części 3.4, 8.4, 8.5 i 9 prezentacji).
 *
 * <p>Jak czyta kod:
 * <ul>
 *   <li>Korzeń to katalog wariantu, np. {@code .../m9/s03_packages_to_modules/step4}. Moduł to
 *       bezpośredni podkatalog korzenia ({@code orders}, {@code inventory}). Pliki leżące w samym korzeniu
 *       nie należą do żadnego modułu (zwykle składają aplikację).</li>
 *   <li>Zależność to import typu z innego modułu tego samego korzenia albo użycie nazwy kwalifikowanej
 *       ({@code ...step4.inventory.Inventory}). Import z gwiazdką liczy się jako {@code modul.*}.</li>
 * </ul>
 *
 * <p>Ograniczenia, o których trzeba powiedzieć na sali: narzędzie czyta tekst źródeł, a nie skompilowany
 * kod, więc tekst w komentarzu traktuje jak kod. Nie widzi też sprzężenia przez wspólną bazę danych, wspólny
 * format danych ani przez czas (slajd 9: „Postacie sprzężenia”) - to właśnie pokazuje scena m9/s00.
 * W prawdziwym projekcie tę samą pracę wykonują ArchUnit, Spring Modulith, moduły Maven albo JPMS.
 */
public final class SourceDependencies {
    private final String rootPackage;
    private final Map<String, TreeSet<String>> usedTypes = new TreeMap<>();

    private SourceDependencies(Path root, String rootPackage) {
        this.rootPackage = rootPackage;
        Pattern reference = Pattern.compile(Pattern.quote(rootPackage) + "\\.(\\w+)(?:\\.[a-z]\\w*)*\\.([A-Z]\\w*|\\*)");
        for (Path module : list(root).filter(Files::isDirectory).toList()) {
            String name = module.getFileName().toString();
            var types = usedTypes.computeIfAbsent(name, key -> new TreeSet<>());
            for (Path file : javaFiles(module)) {
                Matcher matcher = reference.matcher(read(file));
                while (matcher.find()) {
                    if (!matcher.group(1).equals(name)) {
                        types.add(matcher.group(1) + "." + matcher.group(2));
                    }
                }
            }
        }
    }

    /** Zależności w wariancie podanym jako pakiet Javy, np. {@code "pl.training.workshop.m9.s03_x.step4"}. */
    public static SourceDependencies ofPackage(String rootPackage) {
        return new SourceDependencies(Sources.dirOf(rootPackage), rootPackage);
    }

    /** Zależności w dowolnym katalogu (np. {@code @TempDir} w teście samego narzędzia). */
    public static SourceDependencies of(Path root, String rootPackage) {
        return new SourceDependencies(root, rootPackage);
    }

    public String rootPackage() {
        return rootPackage;
    }

    /** Moduły, czyli podkatalogi korzenia. */
    public Set<String> modules() {
        return new TreeSet<>(usedTypes.keySet());
    }

    /** Zależności między modułami, np. {@code "orders -> inventory"}. */
    public Set<String> dependencies() {
        var result = new TreeSet<String>();
        usedTypes.forEach((module, types) -> types.forEach(type -> result.add(module + " -> " + moduleOf(type))));
        return result;
    }

    /** Z jakich typów innych modułów korzysta kod, np. {@code "orders uses inventory.Inventory"}. */
    public Set<String> foreignTypes() {
        var result = new TreeSet<String>();
        usedTypes.forEach((module, types) -> types.forEach(type -> result.add(module + " uses " + type)));
        return result;
    }

    /**
     * Naruszenia listy dozwolonych zależności. Klucz to moduł, wartość to moduły, od których wolno mu
     * zależeć. Moduł nieobecny w mapie nie może zależeć od nikogo.
     */
    public Set<String> violations(Map<String, Set<String>> allowed) {
        var result = new TreeSet<String>();
        for (String dependency : dependencies()) {
            String[] parts = dependency.split(" -> ");
            if (!allowed.getOrDefault(parts[0], Set.of()).contains(parts[1])) {
                result.add(dependency);
            }
        }
        return result;
    }

    /**
     * Naruszenia listy dozwolonych typów: moduł może używać z innych modułów tylko wymienionych typów
     * (interfejs modułu i model opublikowany, slajd 9.3), np. {@code "orders" -> {"inventory.Inventory"}}.
     */
    public Set<String> typeViolations(Map<String, Set<String>> allowedTypes) {
        var result = new TreeSet<String>();
        usedTypes.forEach((module, types) -> types.stream()
                .filter(type -> !allowedTypes.getOrDefault(module, Set.of()).contains(type))
                .forEach(type -> result.add(module + " uses " + type)));
        return result;
    }

    /** Pary modułów zależnych od siebie nawzajem (także pośrednio), np. {@code "loyalty <-> orders"}. */
    public Set<String> cycles() {
        var result = new TreeSet<String>();
        for (String a : usedTypes.keySet()) {
            for (String b : usedTypes.keySet()) {
                if (a.compareTo(b) < 0 && reachable(a).contains(b) && reachable(b).contains(a)) {
                    result.add(a + " <-> " + b);
                }
            }
        }
        return result;
    }

    private Set<String> reachable(String from) {
        var visited = new TreeSet<String>();
        var queue = new ArrayList<>(List.of(from));
        while (!queue.isEmpty()) {
            String current = queue.removeFirst();
            for (String type : usedTypes.getOrDefault(current, new TreeSet<>())) {
                String next = moduleOf(type);
                if (visited.add(next)) {
                    queue.add(next);
                }
            }
        }
        return visited;
    }

    private static String moduleOf(String type) {
        return type.substring(0, type.indexOf('.'));
    }

    private static List<Path> javaFiles(Path dir) {
        try (Stream<Path> files = Files.walk(dir)) {
            return files.filter(path -> path.toString().endsWith(".java")).sorted().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Stream<Path> list(Path dir) {
        try (Stream<Path> files = Files.list(dir)) {
            return files.sorted().toList().stream();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String read(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
