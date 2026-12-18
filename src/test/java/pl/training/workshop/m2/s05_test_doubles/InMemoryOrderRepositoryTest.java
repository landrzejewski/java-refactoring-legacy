package pl.training.workshop.m2.s05_test_doubles;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/s05 kontrakt repozytorium: fake w pamięci")
final class InMemoryOrderRepositoryTest extends OrderRepositoryContract {
    @Override
    protected OrderRepository newRepository() {
        return new InMemoryOrderRepository();
    }
}
