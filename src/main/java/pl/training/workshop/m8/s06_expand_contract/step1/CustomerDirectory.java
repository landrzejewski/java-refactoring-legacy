package pl.training.workshop.m8.s06_expand_contract.step1;

import pl.training.workshop.m8.s06_expand_contract.Customers;
import pl.training.workshop.m8.s06_expand_contract.FeatureFlags;

/**
 * Krok 1: powitanie po imieniu za polityką wdrożenia (flaga wydania) zamiast stałej. Właściciel flagi:
 * zespół Konto; usunąć po 100% przez dwa tygodnie bez wyłącznika awaryjnego.
 */
class CustomerDirectory implements Customers {
    private final CustomerStore store;
    private final FeatureFlags flags;

    CustomerDirectory(CustomerStore store, FeatureFlags flags) {
        this.store = store;
        this.flags = flags;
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
        if (flags.policy(FeatureFlags.FRIENDLY_GREETING).enabledFor(id)) {
            return "Cześć, " + store.firstName(id) + "!";
        }
        return "Dzień dobry, " + store.fullName(id);
    }
}
