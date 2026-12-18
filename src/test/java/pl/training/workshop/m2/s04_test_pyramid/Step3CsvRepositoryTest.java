package pl.training.workshop.m2.s04_test_pyramid;

import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/s04 step3 - test integracyjny pliku CSV")
final class Step3CsvRepositoryTest extends CsvOrderRepositoryIntegrationTest {
    @Override
    protected OrderRepository newRepository(Path file) {
        return new pl.training.workshop.m2.s04_test_pyramid.step3.CsvOrderRepository(file);
    }
}
