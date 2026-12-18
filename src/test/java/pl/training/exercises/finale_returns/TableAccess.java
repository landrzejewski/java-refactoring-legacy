package pl.training.exercises.finale_returns;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Najprostsza kontrola własności tabel (slajd 9.6): który moduł odwołuje się do tabeli, której nie jest
 * właścicielem. Uzupełnia {@code SourceDependencies}, które sprzężenia przez bazę nie widzi wcale.
 *
 * <p>Czyta tekst źródeł i szuka odwołań {@code ShopDatabase.NAZWA}. Nie rozróżnia odczytu od zapisu i nie
 * zobaczy tabeli przekazanej dalej przez zmienną albo importu statycznego - to heurystyka, nie dowód.
 */
final class TableAccess {
    private static final Pattern TABLE = Pattern.compile("ShopDatabase\\.([A-Z_]+)\\b");

    private TableAccess() {
    }

    /**
     * Odwołania do cudzych tabel w postaci {@code "returns uses table ORDERS"}. Tabele nieobecne w mapie
     * właścicieli (np. wspólny dziennik {@code AUDIT}) są pomijane.
     */
    static Set<String> foreignTables(Path root, Map<String, String> owners) {
        var result = new TreeSet<String>();
        for (Path module : directories(root)) {
            String name = module.getFileName().toString();
            for (Path file : javaFiles(module)) {
                Matcher matcher = TABLE.matcher(read(file));
                while (matcher.find()) {
                    String owner = owners.get(matcher.group(1));
                    if (owner != null && !owner.equals(name)) {
                        result.add(name + " uses table " + matcher.group(1));
                    }
                }
            }
        }
        return result;
    }

    private static List<Path> directories(Path root) {
        try (Stream<Path> entries = Files.list(root)) {
            return entries.filter(Files::isDirectory).sorted().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static List<Path> javaFiles(Path dir) {
        try (Stream<Path> files = Files.walk(dir)) {
            return files.filter(path -> path.toString().endsWith(".java")).sorted().toList();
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
