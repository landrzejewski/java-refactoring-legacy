package pl.training.workshop.m9.s03_packages_to_modules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import pl.training.support.SourceDependencies;

/**
 * Samotest reguły architektury: reguła, która nie wykrywa podrzuconego naruszenia, niczego nie chroni.
 * Źródła piszemy do katalogu tymczasowego, więc test nie zależy od żadnego wariantu sceny.
 */
@DisplayName("m9/s03 reguła listy dozwolonych typów")
final class AllowListRuleSelfTest {
    private static final String ROOT = "shop.app";

    @TempDir
    Path root;

    @Test
    @DisplayName("podrzucony import repozytorium magazynu jest naruszeniem")
    void plantedRepositoryImportIsCaught() throws IOException {
        write("orders/OrderService.java", """
                package shop.app.orders;
                import shop.app.inventory.Inventory;
                import shop.app.inventory.StockRepository;
                class OrderService { }
                """);
        write("inventory/Inventory.java", "package shop.app.inventory; public class Inventory { }");

        var violations = SourceDependencies.of(root, ROOT).typeViolations(ShopModulesContractTest.ALLOWED);

        assertEquals(Set.of("orders uses inventory.StockRepository"), violations);
    }

    @Test
    @DisplayName("import z podpakietu modułu też jest naruszeniem - tego widoczność pakietowa nie zablokuje")
    void subpackageImportIsCaught() throws IOException {
        // klasa w podpakiecie musi być publiczna, żeby korzystał z niej pakiet nadrzędny modułu (slajd 9.3)
        write("orders/OrderService.java", """
                package shop.app.orders;
                import shop.app.inventory.persistence.StockTable;
                class OrderService { }
                """);
        write("inventory/persistence/StockTable.java",
                "package shop.app.inventory.persistence; public class StockTable { }");

        var violations = SourceDependencies.of(root, ROOT).typeViolations(ShopModulesContractTest.ALLOWED);

        assertEquals(Set.of("orders uses inventory.StockTable"), violations);
    }

    @Test
    @DisplayName("korzystanie tylko z wejść modułów nie jest naruszeniem")
    void entryPointsOnlyPass() throws IOException {
        write("orders/OrderService.java", """
                package shop.app.orders;
                import shop.app.inventory.Inventory;
                import shop.app.loyalty.Loyalty;
                class OrderService { }
                """);

        assertEquals(Set.of(), SourceDependencies.of(root, ROOT).typeViolations(ShopModulesContractTest.ALLOWED));
    }

    private void write(String relative, String content) throws IOException {
        Path file = root.resolve(relative);
        Files.createDirectories(file.getParent());
        Files.writeString(file, content);
    }
}
