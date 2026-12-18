package pl.training.workshop.m9.tools;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Test samego narzędzia na stałej próbce kodu: import z własnego modułu i import z JDK nie są zależnościami,
 * import z gwiazdką jest, a cykl wykrywa się także wtedy, gdy prowadzi przez kilka modułów.
 */
final class ModuleMapTest {
    @TempDir
    Path dir;

    @Test
    void findsDependenciesCyclesAndTables() throws IOException {
        write("sales/Sales.java", """
                import app.step1.loyalty.Loyalty;
                import app.step1.sales.Sale;
                import java.util.List;
                class Sales { void pay() { db.table("bookings"); db.table("loyalty_points"); } }
                """);
        write("loyalty/Loyalty.java", """
                import app.step1.sales.Sales;
                class Loyalty { void award() { db.table("loyalty_points"); LegacyDb.BOOKINGS.size(); } }
                """);
        write("reports/Reports.java", """
                import app.step1.sales.Sales;
                import app.step1.loyalty.*;
                class Reports { }
                """);

        var map = new ModuleMap(dir.resolve("step1"));

        assertEquals(List.of("loyalty -> sales", "reports -> loyalty", "reports -> sales", "sales -> loyalty"), map.dependencies());
        assertEquals(List.of("loyalty <-> sales"), map.cycles());
        assertEquals(List.of("loyalty uses sales.Sales", "reports uses loyalty.*", "reports uses sales.Sales",
                        "sales uses loyalty.Loyalty"),
                map.foreignTypes());
        assertEquals(List.of("loyalty: BOOKINGS, loyalty_points", "sales: bookings, loyalty_points"), map.tables());
    }

    private void write(String file, String source) throws IOException {
        Path path = dir.resolve("step1").resolve(file);
        Files.createDirectories(path.getParent());
        Files.writeString(path, source);
    }
}
