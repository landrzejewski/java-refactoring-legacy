package pl.training.workshop.m9.s02_tableownership;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import pl.training.workshop.m9.s02_tableownership.step3.Schema;
import pl.training.workshop.m9.tools.ModuleMap;

/** Mapa dostępu do tabel: kto zna którą tabelę wspólnej bazy. */
final class S02TableOwnershipTest {
    private static final Path SCENE = Path.of("src/main/java/pl/training/workshop/m9/s02_tableownership");

    @Test
    void startHasNoImportsBetweenModulesButSharesTables() throws IOException {
        assumeFalse(Files.readString(SCENE.resolve("start/sales/Sales.java")).contains("loyalty.Loyalty"),
                "start podmieniony na późniejszy krok");
        var map = new ModuleMap(SCENE.resolve("start"));
        assertEquals(List.of(), map.dependencies());
        assertEquals(List.of("loyalty: bookings, loyalty_points", "reporting: bookings",
                "sales: bookings, loyalty_points"), map.tables());
    }

    @Test
    void step1LeavesOnlyTheReportReadingSomeoneElsesTable() {
        assertEquals(List.of("loyalty: loyalty_points", "reporting: bookings", "sales: bookings"),
                new ModuleMap(SCENE.resolve("step1")).tables());
    }

    @Test
    void sinceStep2EveryTableHasExactlyOneOwner() {
        for (String step : List.of("step2", "step3")) {
            var map = new ModuleMap(SCENE.resolve(step));
            assertEquals(List.of("loyalty: loyalty_points", "sales: bookings"), map.tables(), step);
            assertEquals(List.of("reporting -> sales", "sales -> loyalty"), map.dependencies(), step);
            assertEquals(List.of(), map.cycles(), step);
        }
    }

    @Test
    void step3SchemaRefusesForeignTables() {
        var loyalty = new Schema(new Database(), "loyalty", "loyalty_points");
        var error = assertThrows(IllegalStateException.class, () -> loyalty.table("bookings"));
        assertEquals("module loyalty does not own table bookings", error.getMessage());
    }
}
