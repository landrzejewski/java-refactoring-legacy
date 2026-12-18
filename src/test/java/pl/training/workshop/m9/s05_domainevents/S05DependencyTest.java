package pl.training.workshop.m9.s05_domainevents;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import pl.training.workshop.m9.tools.ModuleMap;

/** Zdarzenie odwraca zależność: odbiorcy znają sprzedaż, a sprzedaż nie zna odbiorców. */
final class S05DependencyTest {
    private static final Path SCENE = Path.of("src/main/java/pl/training/workshop/m9/s05_domainevents");

    @Test
    void startHasACycleBetweenSalesAndLoyalty() {
        assumeTrue(!Files.exists(SCENE.resolve("start/events")), "start podmieniony na późniejszy krok");
        assertEquals(List.of("loyalty <-> sales"), new ModuleMap(SCENE.resolve("start")).cycles());
    }

    @Test
    void step1HasNoCycles() {
        var map = new ModuleMap(SCENE.resolve("step1"));
        assertEquals(List.of("loyalty -> sales", "notifications -> sales", "sales -> events"), map.dependencies());
        assertEquals(List.of(), map.cycles());
    }

    @Test
    void outboxKeepsSalesIndependentOfItsReceivers() {
        // sprzedaż nie importuje już nic: skrzynka jest jej tabelą, a dostarczaniem zajmuje się events
        assertEquals(List.of("events -> sales", "loyalty -> sales", "notifications -> sales"),
                new ModuleMap(SCENE.resolve("step2")).dependencies());
        var step3 = new ModuleMap(SCENE.resolve("step3"));
        assertEquals(List.of("events -> sales", "loyalty -> events", "loyalty -> sales",
                "notifications -> events", "notifications -> sales"), step3.dependencies());
        assertEquals(List.of(), step3.cycles());
    }
}
