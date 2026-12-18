package pl.training.workshop.m3.s12_cleanarchitecture;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * Reguła zależności (slajd 3.4): kod przypadku użycia nie importuje adapterów ani mechanizmów
 * świata zewnętrznego ({@link RowStore}, {@link Outbox}). Granica, której nikt nie sprawdza,
 * z czasem przestaje obowiązywać, dlatego sprawdzamy importy plików źródłowych.
 * Krok 1 jest punktem odniesienia (przypadek użycia wciąż zna mechanizmy), kroki 3 i 4
 * sprawdzamy dla całego pakietu app. Bez start - ten jest edytowany na żywo.
 */
final class S12DependencyRuleTest {
    private static final Path SCENE = Path.of("src/main/java/pl/training/workshop/m3/s12_cleanarchitecture");

    @Test
    void step1UseCaseStillImportsTheMechanisms() {
        assertEquals(List.of(
                        "import pl.training.workshop.m3.s12_cleanarchitecture.Outbox;",
                        "import pl.training.workshop.m3.s12_cleanarchitecture.RowStore;"),
                forbiddenImports(SCENE.resolve("step1/BookSeats.java")));
    }

    @Test
    void fromStep2UseCaseDependsOnlyOnItsOwnPorts() {
        assertEquals(List.of(), forbiddenImports(SCENE.resolve("step2/BookSeats.java")));
    }

    @Test
    void step3AndStep4AppImportsNeitherAdaptersNorMechanisms() {
        assertEquals(List.of(), forbiddenImportsInPackage("step3/app"), "step3/app");
        assertEquals(List.of(), forbiddenImportsInPackage("step4/app"), "step4/app");
    }

    private static List<String> forbiddenImportsInPackage(String dir) {
        try (Stream<Path> files = Files.list(SCENE.resolve(dir))) {
            return files.filter(file -> file.toString().endsWith(".java")).sorted()
                    .flatMap(file -> forbiddenImports(file).stream().map(line -> file.getFileName() + ": " + line))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static List<String> forbiddenImports(Path file) {
        try {
            return Files.readAllLines(file).stream()
                    .filter(line -> line.startsWith("import "))
                    .filter(line -> line.contains(".adapter.")
                            || line.endsWith("s12_cleanarchitecture.RowStore;")
                            || line.endsWith("s12_cleanarchitecture.Outbox;"))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
