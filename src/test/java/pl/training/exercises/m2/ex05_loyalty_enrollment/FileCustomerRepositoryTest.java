package pl.training.exercises.m2.ex05_loyalty_enrollment;

import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.io.TempDir;

@Tag("integration")
@DisplayName("m2/ex05 kontrakt bazy klientów: plik")
final class FileCustomerRepositoryTest extends CustomerRepositoryContract {
    @TempDir
    Path dir;

    @Override
    protected CustomerRepository newRepository() {
        return new FileCustomerRepository(dir.resolve("customers.txt"));
    }
}
