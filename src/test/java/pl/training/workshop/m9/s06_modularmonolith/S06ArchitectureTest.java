package pl.training.workshop.m9.s06_modularmonolith;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import pl.training.workshop.m9.tools.ModuleMap;

/** Postęp kampanii w liczbach: kto zna czyje tabele, gdzie są cykle i jakie zależności są dozwolone na końcu. */
final class S06ArchitectureTest {
    private static final Path SCENE = Path.of("src/main/java/pl/training/workshop/m9/s06_modularmonolith");

    @Test
    void step1HasModulesThatShareTablesAndFormACycle() {
        var map = new ModuleMap(SCENE.resolve("step1"));
        assertEquals(List.of("loyalty: LOYALTY", "repertoire: SCREENINGS", "reporting: SCREENINGS",
                "sales: BOOKINGS, LOYALTY, SCREENINGS"), map.tables());
        assertEquals(List.of("notifications <-> sales"), map.cycles());
    }

    @Test
    void step2HasNoSharedTablesButStillHasTheCycle() {
        var map = new ModuleMap(SCENE.resolve("step2"));
        assertEquals(List.of(), map.tables());
        assertEquals(List.of("notifications <-> sales"), map.cycles());
    }

    @Test
    void step3RemovesTheCycleWithEvents() {
        var map = new ModuleMap(SCENE.resolve("step3"));
        assertEquals(List.of(), map.tables());
        assertEquals(List.of(), map.cycles());
    }

    @Test
    void step4AllowsOnlyTheseDependencies() {
        var map = new ModuleMap(SCENE.resolve("step4"));
        assertEquals(List.of(
                "loyalty -> sales",
                "notifications -> loyalty", "notifications -> sales", "notifications -> shared",
                "reporting -> repertoire", "reporting -> sales", "reporting -> shared",
                "sales -> payments", "sales -> repertoire", "sales -> shared"), map.dependencies());
        assertEquals(List.of(), map.cycles());
    }

    @Test
    void step4ExposesOnlyTheModuleApi() {
        assertEquals(List.of(
                        "loyalty uses sales.SalesEvent",
                        "notifications uses loyalty.Loyalty", "notifications uses sales.SalesEvent",
                        "notifications uses shared.Formats",
                        "reporting uses repertoire.ScreeningInfo", "reporting uses repertoire.Screenings",
                        "reporting uses sales.BookingService", "reporting uses sales.SoldTickets",
                        "reporting uses shared.Formats",
                        "sales uses payments.LegacyPaymentGateway", "sales uses repertoire.ScreeningInfo",
                        "sales uses repertoire.Screenings", "sales uses shared.Formats"),
                new ModuleMap(SCENE.resolve("step4")).foreignTypes());
    }
}
