package pl.training.workshop.m8.s06_expand_contract.start;

import pl.training.workshop.m8.s06_expand_contract.Customers;

/**
 * Start: katalog klientów. „Flaga” powitania po imieniu jest stałą - włączenie jej wymaga nowego wdrożenia,
 * nie da się włączyć jej części klientów ani wyłączyć w razie awarii.
 */
class CustomerDirectory implements Customers {
    static final boolean FRIENDLY_GREETING = false;

    private final CustomerStore store;

    CustomerDirectory(CustomerStore store) {
        this.store = store;
    }

    @Override
    public void register(String id, String firstName, String lastName) {
        store.register(id, firstName, lastName);
    }

    @Override
    public void rename(String id, String firstName, String lastName) {
        store.rename(id, firstName, lastName);
    }

    @Override
    public String displayName(String id) {
        return store.fullName(id);
    }

    @Override
    public String greeting(String id) {
        if (FRIENDLY_GREETING) {
            return "Cześć, " + store.firstName(id) + "!";
        }
        return "Dzień dobry, " + store.fullName(id);
    }
}
