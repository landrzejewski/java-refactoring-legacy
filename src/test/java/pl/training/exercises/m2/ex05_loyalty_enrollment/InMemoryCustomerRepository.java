package pl.training.exercises.m2.ex05_loyalty_enrollment;

import java.util.HashMap;
import java.util.Map;

import pl.training.support.EventLog;

/** Fake bazy klientów: stan w pamięci, sprawdzany po operacji. Zgodność z plikiem: {@code CustomerRepositoryContract}. */
final class InMemoryCustomerRepository implements CustomerRepository {
    private final Map<String, Customer> customers = new HashMap<>();
    private final EventLog log;

    InMemoryCustomerRepository(EventLog log, Customer... initial) {
        this.log = log;
        for (Customer customer : initial) {
            customers.put(customer.id(), customer);
        }
    }

    @Override
    public Customer find(String customerId) {
        return customers.get(customerId);
    }

    @Override
    public void save(Customer customer) {
        customers.put(customer.id(), customer);
        log.record("save " + customer.id());
    }
}
