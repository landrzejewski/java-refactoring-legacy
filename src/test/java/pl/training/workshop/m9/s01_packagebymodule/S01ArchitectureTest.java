package pl.training.workshop.m9.s01_packagebymodule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import pl.training.workshop.m9.tools.ModuleMap;

/** Co naprawdę zmieniają kroki: nie wynik, tylko to, kto od kogo i od czego zależy. */
final class S01ArchitectureTest {
    private static final Path SCENE = Path.of("src/main/java/pl/training/workshop/m9/s01_packagebymodule");

    @Test
    void startShowsLayersInsteadOfBusinessAreas() {
        assumeTrue(Files.exists(SCENE.resolve("start/service")), "start podmieniony na późniejszy krok");
        assertEquals(List.of("repository -> model", "service -> model", "service -> repository"),
                new ModuleMap(SCENE.resolve("start")).dependencies());
    }

    @Test
    void step1RevealsThatSalesReachesIntoRepositoriesOfOtherModules() {
        assertEquals(List.of(
                        "sales uses loyalty.LoyaltyRepository",
                        "sales uses repertoire.Screening",
                        "sales uses repertoire.ScreeningRepository"),
                new ModuleMap(SCENE.resolve("step1")).foreignTypes());
    }

    @Test
    void step2AndStep3UseOnlyPublishedTypes() {
        for (String step : List.of("step2", "step3")) {
            var map = new ModuleMap(SCENE.resolve(step));
            assertEquals(List.of(
                    "sales uses loyalty.Loyalty",
                    "sales uses repertoire.Repertoire",
                    "sales uses repertoire.ScreeningOffer"), map.foreignTypes(), step);
            assertEquals(List.of(), map.cycles(), step);
        }
    }

    @Test
    void step3HidesRepositoriesFromOtherPackages() throws ClassNotFoundException {
        Class<?> repository = Class.forName("pl.training.workshop.m9.s01_packagebymodule.step3.loyalty.LoyaltyRepository");
        // ten test leży w innym pakiecie, więc widzi klasę tak samo jak obcy moduł
        assertThrows(IllegalAccessException.class, () -> repository.getDeclaredConstructor().newInstance());
    }
}
