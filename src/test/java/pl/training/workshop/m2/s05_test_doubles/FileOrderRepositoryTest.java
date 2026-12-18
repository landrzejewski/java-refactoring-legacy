package pl.training.workshop.m2.s05_test_doubles;

import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.io.TempDir;

@Tag("integration")
@DisplayName("m2/s05 kontrakt repozytorium: plik")
final class FileOrderRepositoryTest extends OrderRepositoryContract {
    @TempDir
    Path dir;

    @Override
    protected OrderRepository newRepository() {
        return new FileOrderRepository(dir.resolve("orders.txt"));
    }
}
