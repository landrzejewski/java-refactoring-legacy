package pl.training.workshop.m9.s03_boundedcontexts;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import pl.training.workshop.m9.tools.ModuleMap;

/**
 * Mapa kontekstów sceny sprawdzana na plikach źródłowych: kto od kogo zależy (ModuleMap) i kto czyta wspólną
 * tabelę screenings (pliki, które używają ScreeningTable).
 */
final class S03ContextMapTest {
    private static final Path SCENE = Path.of("src/main/java/pl/training/workshop/m9/s03_boundedcontexts");

    @Test
    void step1StillDependsOnTheSharedModel() {
        assertEquals(List.of("repertoire uses model.Screening", "sales uses model.Screening",
                "settlement uses model.Screening"), new ModuleMap(SCENE.resolve("step1")).foreignTypes());
    }

    @Test
    void step2HasIndependentModelsButEveryoneReadsTheSameTable() {
        assertEquals(List.of(), new ModuleMap(SCENE.resolve("step2")).dependencies());
        assertEquals(List.of("repertoire/Repertoire.java", "sales/Sales.java", "settlement/Settlements.java"),
                tableReaders("step2"));
    }

    @Test
    void step3HasOneUpstreamContextWithAPublishedLanguage() {
        assertEquals(List.of(
                        "sales uses repertoire.Repertoire", "sales uses repertoire.ScreeningDetails",
                        "settlement uses repertoire.Repertoire", "settlement uses repertoire.ScreeningDetails"),
                new ModuleMap(SCENE.resolve("step3")).foreignTypes());
        // właściciel tabeli jest jeden: pozostali dostają od niego ScreeningDetails
        assertEquals(List.of("repertoire/Repertoire.java"), tableReaders("step3"));
    }

    /** Pliki wariantu, które czytają wspólną tabelę screenings. */
    private static List<String> tableReaders(String step) {
        Path variant = SCENE.resolve(step);
        try (Stream<Path> files = Files.walk(variant)) {
            return files.filter(file -> file.toString().endsWith(".java"))
                    .filter(file -> read(file).contains("ScreeningTable."))
                    .map(file -> variant.relativize(file).toString().replace('\\', '/'))
                    .sorted()
                    .toList();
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
