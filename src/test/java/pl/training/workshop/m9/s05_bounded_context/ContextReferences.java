package pl.training.workshop.m9.s05_bounded_context;

import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import pl.training.support.Sources;

/**
 * Pomocnik testów architektury sceny: kto w jednym kontekście zna typy innych kontekstów - z dokładnością
 * do pliku, a nie tylko modułu ({@code SourceDependencies} mówi „accounting zależy od catalog”, a my chcemy
 * wiedzieć, czy robi to tylko tłumacz).
 */
final class ContextReferences {
    private ContextReferences() {
    }

    /** Wpisy w postaci {@code "CatalogTranslator uses catalog.CatalogProduct"} dla plików modułu {@code module}. */
    static Set<String> foreignTypesByFile(String variantPackage, String module, Set<String> ignored) {
        Pattern reference = Pattern.compile(Pattern.quote(variantPackage) + "\\.(\\w+)(?:\\.[a-z]\\w*)*\\.([A-Z]\\w*)");
        var result = new TreeSet<String>();
        for (Path file : Sources.javaFiles(variantPackage + "." + module)) {
            String fileName = file.getFileName().toString().replace(".java", "");
            Matcher matcher = reference.matcher(Sources.read(file));
            while (matcher.find()) {
                String type = matcher.group(1) + "." + matcher.group(2);
                if (!matcher.group(1).equals(module) && !ignored.contains(type)) {
                    result.add(fileName + " uses " + type);
                }
            }
        }
        return result;
    }

    /** Pliki modułu, w których występuje którykolwiek z podanych literałów (np. kategorie katalogu). */
    static Set<String> filesContaining(String variantPackage, String module, Set<String> literals) {
        var result = new TreeSet<String>();
        for (Path file : Sources.javaFiles(variantPackage + "." + module)) {
            String text = Sources.read(file);
            if (literals.stream().anyMatch(text::contains)) {
                result.add(file.getFileName().toString().replace(".java", ""));
            }
        }
        return result;
    }
}
