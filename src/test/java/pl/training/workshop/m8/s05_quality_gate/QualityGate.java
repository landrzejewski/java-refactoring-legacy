package pl.training.workshop.m8.s05_quality_gate;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

import pl.training.support.Sources;

/**
 * Bramka jakości dla kodu dziedziny wariantu (slajdy 8.5). Dwa niezależne źródła sygnałów:
 * <ul>
 *   <li>reguły tekstowe: {@code System.out}/{@code System.err}, komentarz TODO, {@code @SuppressWarnings}
 *       bez uzasadnienia albo wyłączające wszystko;</li>
 *   <li>kompilator z {@code -Xlint:all} uruchomiony w teście (javax.tools) - ostrzeżenia jako naruszenia.</li>
 * </ul>
 * Każde naruszenie ma miejsce ({@code plik:linia reguła}) i klucz do stanu bazowego bez numeru linii
 * ({@code plik reguła treść-linii}), żeby poprawka kilka linii wyżej nie unieważniała całej listy.
 */
final class QualityGate {
    static final String BASELINE = "quality-baseline.txt";

    private static final Comparator<Violation> ORDER =
            Comparator.comparing(Violation::file).thenComparing(Violation::line).thenComparing(Violation::rule);

    record Violation(String file, int line, String rule, String code) {
        /** Dla autora zmiany: gdzie i co. */
        String location() {
            return file + ":" + line + " " + rule;
        }

        /** Dla stanu bazowego: odporny na przesunięcia linii. */
        String key() {
            return file + " " + rule + " " + code;
        }
    }

    private QualityGate() {
    }

    /** Reguły tekstowe dla jednego pliku. */
    static List<Violation> textRules(String file, String source) {
        List<Violation> result = new ArrayList<>();
        List<String> lines = source.lines().toList();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            String code = line.strip();
            if (line.contains("System.out.") || line.contains("System.err.")) {
                result.add(new Violation(file, i + 1, "SYSTEM_OUT", code));
            }
            if (line.contains("TODO")) {
                result.add(new Violation(file, i + 1, "TODO", code));
            }
            if (line.contains("@SuppressWarnings(\"all\")")) {
                result.add(new Violation(file, i + 1, "SUPPRESS_ALL", code));
            } else if (line.contains("@SuppressWarnings") && !line.contains("// powód:")) {
                result.add(new Violation(file, i + 1, "SUPPRESS_WITHOUT_REASON", code));
            }
        }
        return result;
    }

    /**
     * Ostrzeżenia {@code javac -Xlint:all} dla plików {@code checked}. Pliki {@code context} (np. kontrakt sceny)
     * są kompilowane razem z nimi, ale ich ostrzeżenia się pomija.
     */
    static List<Violation> compilerWarnings(List<Path> checked, List<Path> context, Path outDir) {
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        List<Path> all = Stream.concat(checked.stream(), context.stream()).toList();
        try (StandardJavaFileManager files = javac.getStandardFileManager(diagnostics, Locale.ROOT, StandardCharsets.UTF_8)) {
            List<String> options = List.of("-Xlint:all", "-proc:none", "-implicit:none", "-d", outDir.toString());
            javac.getTask(null, files, diagnostics, options, null, files.getJavaFileObjectsFromPaths(all)).call();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        List<Violation> result = new ArrayList<>();
        for (Diagnostic<? extends JavaFileObject> diagnostic : diagnostics.getDiagnostics()) {
            boolean warning = diagnostic.getKind() == Diagnostic.Kind.WARNING
                    || diagnostic.getKind() == Diagnostic.Kind.MANDATORY_WARNING;
            if (diagnostic.getKind() == Diagnostic.Kind.ERROR) {
                throw new IllegalStateException("kod się nie kompiluje: " + diagnostic);
            }
            if (!warning || diagnostic.getSource() == null) {
                continue;
            }
            Path source = Path.of(diagnostic.getSource().toUri());
            if (checked.stream().noneMatch(path -> sameFile(path, source))) {
                continue;
            }
            int line = (int) diagnostic.getLineNumber();
            String code = Sources.read(source).lines().toList().get(line - 1).strip();
            result.add(new Violation(source.getFileName().toString(), line, "javac[" + lintCategory(diagnostic.getCode()) + "]", code));
        }
        result.sort(ORDER);
        return result;
    }

    /** Kategoria {@code -Xlint} odczytana z kodu komunikatu kompilatora. */
    static String lintCategory(String code) {
        if (code.contains("raw.class.use")) {
            return "rawtypes";
        }
        if (code.contains("unchecked") || code.contains("prob.found.req")) {
            return "unchecked";
        }
        if (code.contains("deprecated")) {
            return "deprecation";
        }
        if (code.contains("fall-through")) {
            return "fallthrough";
        }
        return code;
    }

    /** Wszystkie naruszenia wariantu, posortowane (ten sam kod daje zawsze ten sam wynik). */
    static List<Violation> scan(String variantPackage, Path outDir) {
        List<Path> variantFiles = Sources.javaFiles(variantPackage);
        Path sceneDir = Sources.dirOf(variantPackage).getParent();
        List<Path> contract;
        try (Stream<Path> files = Files.list(sceneDir)) {
            contract = files.filter(path -> path.toString().endsWith(".java")).sorted().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        List<Violation> result = new ArrayList<>();
        for (Path file : variantFiles) {
            result.addAll(textRules(file.getFileName().toString(), Sources.read(file)));
        }
        result.addAll(compilerWarnings(variantFiles, contract, outDir));
        result.sort(ORDER);
        return result;
    }

    /** Stan bazowy wariantu: plik {@value #BASELINE} w katalogu wariantu (linie z # to komentarze). */
    static List<String> baseline(String variantPackage) {
        Path file = Sources.dirOf(variantPackage).resolve(BASELINE);
        return Sources.read(file).lines().filter(line -> !line.isBlank() && !line.startsWith("#")).toList();
    }

    static boolean hasBaseline(String variantPackage) {
        return Files.exists(Sources.dirOf(variantPackage).resolve(BASELINE));
    }

    private static boolean sameFile(Path a, Path b) {
        return a.toAbsolutePath().normalize().equals(b.toAbsolutePath().normalize());
    }
}
