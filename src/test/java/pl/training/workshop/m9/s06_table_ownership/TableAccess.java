package pl.training.workshop.m9.s06_table_ownership;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import pl.training.support.Sources;

/**
 * Pomocnik sceny: macierz „moduł zna tabelę” zbudowana z literałów nazw tabel w źródłach modułów.
 * {@code SourceDependencies} tego nie widzi - dla analizy importów wspólna tabela nie jest zależnością.
 * Heurystyka jest celowo prosta: szuka napisu {@code "orders"} albo {@code "loyalty_points"} w plikach modułu.
 */
final class TableAccess {
    /** Właściciel każdej tabeli: jedyny moduł, który może ją znać. */
    static final Map<String, String> OWNERS = Map.of("orders", "orders", "loyalty_points", "loyalty");

    private TableAccess() {
    }

    /** Wpisy {@code "moduł -> tabela"} dla modułów, które znają cudzą tabelę. */
    static Set<String> foreignTables(String variantPackage) {
        var result = new TreeSet<String>();
        for (String module : Set.of("orders", "loyalty", "reports")) {
            String text = sourceOf(variantPackage + "." + module);
            OWNERS.forEach((table, owner) -> {
                if (!owner.equals(module) && text.contains("\"" + table + "\"")) {
                    result.add(module + " -> " + table);
                }
            });
        }
        return result;
    }

    /** Czy pliki modułu zawierają któryś z literałów (np. kody statusów zamówień). */
    static boolean contains(String packageName, Set<String> literals) {
        String text = sourceOf(packageName);
        return literals.stream().anyMatch(text::contains);
    }

    private static String sourceOf(String packageName) {
        if (!Files.isDirectory(Sources.MAIN.resolve(packageName.replace('.', '/')))) {
            return "";
        }
        var text = new StringBuilder();
        for (Path file : Sources.javaFiles(packageName)) {
            text.append(Sources.read(file));
        }
        return text.toString();
    }
}
