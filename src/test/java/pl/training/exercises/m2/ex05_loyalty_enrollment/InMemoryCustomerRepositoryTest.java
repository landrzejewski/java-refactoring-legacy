package pl.training.exercises.m2.ex05_loyalty_enrollment;

import org.junit.jupiter.api.DisplayName;

import pl.training.support.EventLog;

@DisplayName("m2/ex05 kontrakt bazy klientów: fake w pamięci")
final class InMemoryCustomerRepositoryTest extends CustomerRepositoryContract {
    @Override
    protected CustomerRepository newRepository() {
        return new InMemoryCustomerRepository(new EventLog());
    }
}
