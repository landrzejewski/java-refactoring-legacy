package pl.training.workshop.m2.s04_test_pyramid;

import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/s04 step4 - test integracyjny pliku CSV")
final class Step4CsvRepositoryTest extends CsvOrderRepositoryIntegrationTest {
    @Override
    protected OrderRepository newRepository(Path file) {
        return new pl.training.workshop.m2.s04_test_pyramid.step4.CsvOrderRepository(file);
    }
}
