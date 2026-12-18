package pl.training.workshop.m8.s06_expand_contract.step4;

import pl.training.workshop.m8.s06_expand_contract.CustomerTable;
import pl.training.workshop.m8.s06_expand_contract.Customers;
import pl.training.workshop.m8.s06_expand_contract.FeatureFlags;

/** Składanie modułu klientów. */
public final class CustomerModule {
    private CustomerModule() {
    }

    /** Punkt wejścia używany przez testy – nie zmieniaj sygnatury. Migracja schematu przy starcie. */
    public static Customers create(CustomerTable table, FeatureFlags flags) {
        CustomerSchema.expand(table);
        return new CustomerDirectory(new CustomerStore(table, flags), flags);
    }
}
