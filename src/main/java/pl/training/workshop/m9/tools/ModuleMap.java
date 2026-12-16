package pl.training.workshop.m9.tools;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Narzędzie modułu 9: najprostsza mapa modułów bez bibliotek. Moduł to podkatalog wariantu sceny
 * (np. step2/sales). Mapa powstaje z plików źródłowych: importy mówią, kto od kogo zależy,
 * a wywołania {@code table("...")} i pola {@code LegacyDb.TABELA} - kto dotyka której tabeli.
 * <p>W projekcie produkcyjnym to samo robią ArchUnit, Spring Modulith, moduły Maven albo JPMS.
 */
public final class ModuleMap {
    private static final Pattern TABLE = Pattern.compile("\\btable\\(\"(\\w+)\"\\)|\\bLegacyDb\\.([A-Z]+)\\b");

    private final Map<String, TreeSet<String>> foreignTypes = new TreeMap<>();
    private final Map<String, TreeSet<String>> tables = new TreeMap<>();

    /** @param variant katalog wariantu, np. .../s01_packagebymodule/step1 */
    public ModuleMap(Path variant) {
        Pattern moduleImport = Pattern.compile(
                "(?m)^import (?:static )?[\\w.]+\\." + variant.getFileName() + "\\.(\\w+)\\.(\\w+)");
        for (Path module : list(variant).filter(Files::isDirectory).toList()) {
            String name = module.getFileName().toString();
            var types = foreignTypes.computeIfAbsent(name, key -> new TreeSet<>());
            var touched = tables.computeIfAbsent(name, key -> new TreeSet<>());
            for (Path file : list(module).filter(path -> path.toString().endsWith(".java")).toList()) {
                String source = read(file);
                moduleImport.matcher(source).results()
                        .filter(match -> !match.group(1).equals(name))
                        .forEach(match -> types.add(match.group(1) + "." + match.group(2)));
                TABLE.matcher(source).results().forEach(match ->
                        touched.add(match.group(1) != null ? match.group(1) : match.group(2)));
            }
        }
    }

    /** Zależności między modułami, np. "sales -> loyalty". */
    public List<String> dependencies() {
        var result = new TreeSet<String>();
        foreignTypes.forEach((module, types) ->
                types.forEach(type -> result.add(module + " -> " + type.substring(0, type.indexOf('.')))));
        return List.copyOf(result);
    }

    /** Z jakich typów innych modułów korzysta kod, np. "sales uses loyalty.Loyalty". */
    public List<String> foreignTypes() {
        return foreignTypes.entrySet().stream()
                .flatMap(entry -> entry.getValue().stream().map(type -> entry.getKey() + " uses " + type))
                .toList();
    }

    /** Pary modułów, które zależą od siebie nawzajem (także pośrednio), np. "loyalty <-> sales". */
    public List<String> cycles() {
        var result = new TreeSet<String>();
        for (String a : foreignTypes.keySet()) {
            for (String b : foreignTypes.keySet()) {
                if (a.compareTo(b) < 0 && reachable(a).contains(b) && reachable(b).contains(a)) {
                    result.add(a + " <-> " + b);
                }
            }
        }
        return List.copyOf(result);
    }

    /** Które tabele zna moduł, np. "loyalty: bookings, loyalty_points". Moduły bez tabel są pominięte. */
    public List<String> tables() {
        return tables.entrySet().stream()
                .filter(entry -> !entry.getValue().isEmpty())
                .map(entry -> entry.getKey() + ": " + String.join(", ", entry.getValue()))
                .toList();
    }

    private TreeSet<String> reachable(String from) {
        var visited = new TreeSet<String>();
        visit(from, visited);
        return visited;
    }

    private void visit(String module, TreeSet<String> visited) {
        for (String type : foreignTypes.getOrDefault(module, new TreeSet<>())) {
            String next = type.substring(0, type.indexOf('.'));
            if (visited.add(next)) {
                visit(next, visited);
            }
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
