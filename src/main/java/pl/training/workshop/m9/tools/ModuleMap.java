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
 * Narzędzie modułu 9: najprostsza mapa modułów bez bibliotek, około stu linii. Testy architektury scen
 * (S01ArchitectureTest, S02TableOwnershipTest, S03ContextMapTest, S05DependencyTest, S06ArchitectureTest)
 * budują ją dla jednego wariantu sceny i porównują wynik z listą zapisaną w teście.
 *
 * <p>Jak czyta kod:
 * <ul>
 *   <li>Moduł to bezpośredni podkatalog wariantu, np. {@code step2/sales}. Pliki leżące w samym wariancie
 *       (np. {@code CinemaApp}, {@code CinemaManager}, {@code LegacyDb}) nie należą do żadnego modułu: składają
 *       aplikację albo udają wspólną bazę.</li>
 *   <li>Zależność to import typu z innego modułu tego samego wariantu, np. {@code import ...step2.loyalty.Loyalty}
 *       w pliku z {@code sales} daje "sales -> loyalty". Import typu zagnieżdżonego liczy się jako użycie typu
 *       zewnętrznego ({@code SalesEvent.TicketsPaid} to "sales.SalesEvent"), a import z gwiazdką jako "sales.*".</li>
 *   <li>Dostęp do tabeli to tekst {@code table("nazwa")} (scena s02) albo pole wspólnej bazy {@code LegacyDb.NAZWA}
 *       (scena s06).</li>
 * </ul>
 *
 * <p>Ograniczenia, o których trzeba powiedzieć na sali: narzędzie czyta tekst, a nie skompilowany kod. Nie widzi
 * nazw kwalifikowanych użytych bez importu, nie widzi tabel, do których dociera się inaczej niż przez wzorce wyżej,
 * a tekst w komentarzu traktuje jak kod. Wystarcza do pokazania zasady, ale nie do pilnowania prawdziwego systemu.
 * W projekcie produkcyjnym to samo robią ArchUnit, Spring Modulith, moduły Maven albo JPMS.
 */
public final class ModuleMap {
    private static final Pattern TABLE = Pattern.compile("\\btable\\(\"(\\w+)\"\\)|\\bLegacyDb\\.([A-Z]+)\\b");

    private final Map<String, TreeSet<String>> foreignTypes = new TreeMap<>();
    private final Map<String, TreeSet<String>> tables = new TreeMap<>();

    /** @param variant katalog wariantu, np. .../s01_packagebymodule/step1 */
    public ModuleMap(Path variant) {
        Pattern moduleImport = Pattern.compile(
                "(?m)^import (?:static )?[\\w.]+\\." + variant.getFileName() + "\\.(\\w+)\\.(\\w+|\\*)");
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
