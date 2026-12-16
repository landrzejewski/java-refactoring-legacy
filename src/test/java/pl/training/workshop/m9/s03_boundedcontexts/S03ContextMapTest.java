package pl.training.workshop.m9.s03_boundedcontexts;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import pl.training.workshop.m9.tools.ModuleMap;

/** Mapa kontekstów sceny sprawdzana na plikach źródłowych. */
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
    }

    @Test
    void step3HasOneUpstreamContextWithAPublishedLanguage() {
        assertEquals(List.of(
                        "sales uses repertoire.Repertoire", "sales uses repertoire.ScreeningDetails",
                        "settlement uses repertoire.Repertoire", "settlement uses repertoire.ScreeningDetails"),
                new ModuleMap(SCENE.resolve("step3")).foreignTypes());
    }
}
